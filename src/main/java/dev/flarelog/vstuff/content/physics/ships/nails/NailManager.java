package dev.flarelog.vstuff.content.physics.ships.nails;

import dev.flarelog.vstuff.content.physics.VSUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class NailManager extends SavedData {

    private final Map<Integer, NailTwo> nails = new HashMap<>();
    private final AtomicInteger idCounter = new AtomicInteger();

    public NailManager() {
        
    }

    public NailManager(CompoundTag tag) {
        ListTag nailsList = tag.getList("nails");
        for (Tag nailTag : nailsList) {

        }
    }

    public static NailManager getInstance(ServerLevel level) {
        level.getDataStorage().computeIfAbsent()
    }

    public int addNail(ServerLevel level, BlockPos pos, Direction direction, double rotation) {
        Long ship = VSUtil.getLoadedShipIdAtPos(level, pos);
        int id = idCounter.getAndIncrement();
        NailTwo nail = new NailTwo(rotation, direction, pos, null, ship, null, id);
        nails.put(id, nail);
        return id;
    }

    public NailTwo getNail(int id) {
        return nails.get(id);
    }

    public NailTwo getNailAt(BlockPos pos, Direction direction) {
        for (NailTwo nail : nails.values()) {
            if (nail.pos.equals(pos) && nail.direction == direction) {
                return nail;
            }
        }
        return null;
    }

    public NailTwo getNailTargeting(Long shipId) {
        for (NailTwo nail : nails.values()) {
            if (Objects.equals(nail.targetShip, shipId)) {
                return nail;
            }
        }
        return null;
    }

    public List<NailTwo> getNailsOnShip(Long shipId) {
        List<NailTwo> nailsOnShip = new ArrayList<>();
        for (NailTwo nail : nails.values()) {
            if (Objects.equals(nail.targetShip, shipId)) {
                nailsOnShip.add(nail);
            }
        }
        return nailsOnShip;
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag) {
        return null;
    }
}
