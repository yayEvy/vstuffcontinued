package dev.flarelog.vstuff.content.ropes.type.data.model;

import dev.flarelog.vstuff.content.ropes.type.data.Expr;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class CapsuleShapeParams {
    private final String type = "capsule";
    private final double radius;
    private final Expr<Double> halfLength;
}
