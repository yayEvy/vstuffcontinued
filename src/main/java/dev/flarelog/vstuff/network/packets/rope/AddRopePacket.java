package dev.flarelog.vstuff.network.packets.rope;

import com.simibubi.create.foundation.networking.SimplePacketBase;
import dev.flarelog.vstuff.internal.utility.CodecUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import dev.flarelog.vstuff.client.ClientRopeManager;
import dev.flarelog.vstuff.content.ropes.Rope;

public class AddRopePacket extends SimplePacketBase {

    private final Rope rope;

    public AddRopePacket(Rope rope) {
        this.rope = rope;
    }

    public AddRopePacket(FriendlyByteBuf buffer) {
        this.rope = CodecUtil.decodeFromTag(buffer.readAnySizeNbt(), Rope.FULL_CODEC);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeNbt((CompoundTag) CodecUtil.encodeToTag(rope, Rope.FULL_CODEC));
    }

    @Override
    public boolean handle(NetworkEvent.Context context) {
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientRopeManager.addClientConstraint(rope.getRopeId(), rope)));
        return true;
    }
}
