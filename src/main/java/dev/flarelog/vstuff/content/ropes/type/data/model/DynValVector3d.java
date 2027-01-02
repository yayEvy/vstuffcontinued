package dev.flarelog.vstuff.content.ropes.type.data.model;

import dev.flarelog.vstuff.content.ropes.type.data.Expr;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class DynValVector3d {
    private final Expr<Double> x;
    private final Expr<Double> y;
    private final Expr<Double> z;
}
