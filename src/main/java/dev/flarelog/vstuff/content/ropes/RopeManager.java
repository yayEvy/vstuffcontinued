package dev.flarelog.vstuff.content.ropes;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import dev.flarelog.vstuff.VStuff;
import dev.flarelog.vstuff.content.ropes.data.RopeResult;
import dev.flarelog.vstuff.content.ropes.data.RopeSegment;
import dev.flarelog.vstuff.content.ropes.style.RopeStyle;
import dev.flarelog.vstuff.content.ropes.api.IRopeActor;
import dev.flarelog.vstuff.internal.utility.CodecUtil;
import dev.flarelog.vstuff.internal.utility.RopeUtil;
import dev.flarelog.vstuff.network.VStuffPackets;
import dev.flarelog.vstuff.network.packets.rope.AddRopePacket;
import dev.flarelog.vstuff.network.packets.rope.ClearAllRopesPacket;
import dev.flarelog.vstuff.network.packets.rope.RemoveRopePacket;
import dev.flarelog.vstuff.network.packets.rope.UpdateRopeBodiesPacket;
import lombok.RequiredArgsConstructor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import org.slf4j.Logger;
import org.valkyrienskies.core.api.events.PhysTickEvent;
import org.valkyrienskies.core.internal.joints.VSJoint;
import org.valkyrienskies.core.internal.world.VsiPhysLevel;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

@RequiredArgsConstructor
public class RopeManager extends SavedData {

    public static final Logger LOGGER = LogUtils.getLogger();
    public static final String FORMAT_VERSION = "v1";
    private static final String DATA_NAME = "vstuff_phys_ropes";
    private final Set<Integer> needsCollisionFilter = ConcurrentHashMap.newKeySet();
    private final ServerLevel level;

    private final AtomicInteger nextId = new AtomicInteger(0);

    private final ConcurrentHashMap<Integer, Rope> ropes = new ConcurrentHashMap<>();
    private final List<Pair<Rope, Consumer<RopeResult>>> queued = new CopyOnWriteArrayList<>();

    public static void syncAllRopesToPlayer(ServerPlayer player) {
        RopeManager manager = RopeManager.get(player.serverLevel());
        VStuffPackets.channel().send(PacketDistributor.PLAYER.with(() -> player), new ClearAllRopesPacket());

        VStuff.LOGGER.info("Syncing all ropes to player {} ({})", player.getName().getString(), player.getUUID());


        for (Rope rope : manager.getRopeList()) {
            VStuffPackets.channel().send(PacketDistributor.PLAYER.with(() -> player), new AddRopePacket(rope));
        }
    }

    public static RopeManager get(ServerLevel level) {
        DimensionDataStorage storage = level.getDataStorage();
        return storage.computeIfAbsent((tag) -> RopeManager.load(tag, level), () -> new RopeManager(level), DATA_NAME);
    }

    public List<Rope> getRopeList() {
        return ropes.values().stream().toList();
    }

    public static RopeManager load(CompoundTag tag, ServerLevel level) {
        RopeManager data = new RopeManager(level);

        ListTag ropeList = tag.getList("ropes", Tag.TAG_COMPOUND);
        for (Tag ropeTag : ropeList) {

            Rope rope = CodecUtil.decodeFromTag(ropeTag, Rope.FULL_CODEC);

            data.ropes.put(rope.getRopeId(), rope);
            data.needsCollisionFilter.add(rope.getRopeId());
        }
        data.nextId.set(tag.getInt("nextId"));
        VStuff.LOGGER.info("Loaded {} ropes from saved data. Format Version: {}", data.ropes.size(), tag.getString("formatVersion"));
        return data;
    }

    public static void physTicker(PhysTickEvent event) {
        ServerLevel level = ServerLifecycleHooks.getCurrentServer().getLevel(VSGameUtilsKt.getResourceKey(event.getWorld().getDimension()));
        if (level == null) return;
        RopeManager manager = RopeManager.get(level);
        manager.physTick(event);
    }

    public void physTick(PhysTickEvent event) {
        VsiPhysLevel physLevel = (VsiPhysLevel) event.getWorld();

        for (Rope rope : this.ropes.values()) {
            Integer id = rope.getRopeId();
            if (needsCollisionFilter.contains(id)) {
                if (!RopeUtil.applyCollisionFilter(rope, physLevel)) continue;
                needsCollisionFilter.remove(id);
            }
            rope.physTick(physLevel, this.level, this, event.getDelta());
        }

        for (Pair<Rope, Consumer<RopeResult>> value : this.queued) {
            int index = this.queued.indexOf(value);
            Rope rope = value.getFirst();
            Consumer<RopeResult> resultConsumer = value.getSecond();
            if (rope.allBodiesCreated(physLevel)) {
                if (createJoints(physLevel, rope)) {
                    RopeUtil.applyCollisionFilter(rope, physLevel);
                    this.level.getServer().execute(() -> this.addRope(rope, resultConsumer));
                } else {
                    this.level.getServer().execute(() -> {
                        rope.cleanup(this.level);
                        resultConsumer.accept(RopeResult.withMessage("message.rope.fail_unknown"));
                    });
                }
                this.queued.remove(index);
            }
        }
    }

    private boolean createJoints(VsiPhysLevel level, Rope rope) {
        for (RopeSegment segment : rope.getSegments()) {
            List<Either<Integer, VSJoint>> js = segment.joints();
            for (int k = 0; k < js.size(); k++) {
                VSJoint pending = js.get(k).right().orElse(null);
                if (pending == null) continue;
                int id = level.addJoint(pending);
                if (id == -1) {
                    LOGGER.warn("Invalid joint id received when creating phys rope! Discarding it....");
                    return false;
                }
                js.set(k, Either.left(id));
            }
        }
        return true;
    }

    private void addRope(Rope rope, Consumer<RopeResult> resultConsumer) {
        rope.setRopeId(nextId.incrementAndGet());

        ropes.put(rope.getRopeId(), rope);

        IRopeActor actor0 = IRopeActor.getAt(level, rope.getPosData0());
        IRopeActor actor1 = IRopeActor.getAt(level, rope.getPosData1());
        if (actor0 != null) {
            if (!actor0.canAttach()) {
                RopeFactory.removeAndCleanupRope(rope, level);
                resultConsumer.accept(RopeResult.withMessage("message.rope.actor_connected"));
                return;
            }
            actor0.connectRope(rope.getRopeId());
        }

        if (actor1 != null) {
            if (!actor1.canAttach()) {
                RopeFactory.removeAndCleanupRope(rope, level);
                resultConsumer.accept(RopeResult.withMessage("message.rope.actor_connected"));
                return;
            }
            actor1.connectRope(rope.getRopeId());
        }
        resultConsumer.accept(RopeResult.validResult(rope));
        VStuffPackets.channel().send(PacketDistributor.DIMENSION.with(level::dimension), new AddRopePacket(rope));
        setDirty();
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag tag) {
        ListTag ropeList = new ListTag();
        for (Map.Entry<Integer, Rope> entry : ropes.entrySet()) {
            ropeList.add(CodecUtil.encodeToTag(entry.getValue(), Rope.FULL_CODEC));
        }
        tag.put("ropes", ropeList);
        tag.putInt("nextId", nextId.get());
        tag.putString("formatVersion", FORMAT_VERSION);
        return tag;
    }

    public void removeRope(Integer id) {
        Rope rope = ropes.remove(id);
        needsCollisionFilter.remove(id);

        IRopeActor actor0 = IRopeActor.getAt(level, rope.getPosData0());
        IRopeActor actor1 = IRopeActor.getAt(level, rope.getPosData1());
        if (actor0 != null) {
            actor0.removeRope(id);
        }

        if (actor1 != null) {
            actor1.removeRope(id);
        }

        VStuffPackets.channel().send(PacketDistributor.DIMENSION.with(level::dimension), new RemoveRopePacket(id));

        setDirty();
    }

    public boolean hasRope(Integer id) {
        return ropes.containsKey(id);
    }

    public Rope getRope(Integer id) {
        return ropes.get(id);
    }

    public List<Integer> getIdList() {
        return ropes.keySet().stream().toList();
    }

    public void saveNow(ServerLevel level) {
        setDirty();

        level.getDataStorage().save();
    }

    public void queue(Rope rope, Consumer<RopeResult> resultCallback) {
        this.queued.add(new Pair<>(rope, resultCallback));
    }

    private void cleanupRope(Rope rope, VsiPhysLevel level) {
        if (rope.getRopeId() != null) {
            this.ropes.remove(rope.getRopeId());
            this.needsCollisionFilter.remove(rope.getRopeId());
        }
        for (RopeSegment segment : rope.getSegments()) {
            segment.joints().forEach(j -> j.left().ifPresent(level::removeJoint));
        }
    }

    public void breakRope(Rope rope, Vector3d at) {
        if (rope.getRopeId() == null || ropes.get(rope.getRopeId()) != rope) return; // already gone
        LOGGER.info("Rope {} snapped at {} (tension {})", rope.getRopeId(), at, rope.getTensionHandler().getMaxTension());

        BlockPos pos = BlockPos.containing(at.x, at.y, at.z);
        RopeStyle style = rope.getStyle(this.level.registryAccess());
        level.playSound(null, at.x, at.y, at.z, style.snapSound().isEmpty() ? style.breakSound() : style.snapSound().get(), SoundSource.BLOCKS, 1f, 0.8f); // TODO: Make data driven
        RopeUtil.createRopeDrop(level, pos, rope.getStyleKey());
        RopeFactory.removeAndCleanupRope(rope, level);
    }

    public void ropeChanged(Rope rope) {
        if (rope.getRopeId() == null || !ropes.containsKey(rope.getRopeId())) return;
        VStuffPackets.channel().send(PacketDistributor.DIMENSION.with(level::dimension), new UpdateRopeBodiesPacket(rope));
        setDirty();
    }
}
