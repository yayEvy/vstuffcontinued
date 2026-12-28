package dev.flarelog.vstuff.content.ropes.type.data;

import com.mojang.datafixers.util.Either;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class CapsuleShapeParams {
    private final String type = "capsule";
    private final double radius;
    private final Either<Double, String> halfLength;
}
