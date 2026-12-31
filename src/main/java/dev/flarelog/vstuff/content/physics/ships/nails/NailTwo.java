package dev.flarelog.vstuff.content.physics.ships.nails;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public class NailTwo {
    public Double rotation = 0.0;
    public Direction direction;
    public BlockPos pos;
    public BlockPos targetPos;
    public Long ship;
    public Long targetShip;
    public final int id;

    public NailTwo(Double rotation, Direction direction, BlockPos pos, BlockPos targetPos, Long ship, Long targetShip, int id) {
        this.rotation = rotation;
        this.direction = direction;
        this.pos = pos;
        this.targetPos = targetPos;
        this.ship = ship;
        this.targetShip = targetShip;
        this.id = id;
    }

}
