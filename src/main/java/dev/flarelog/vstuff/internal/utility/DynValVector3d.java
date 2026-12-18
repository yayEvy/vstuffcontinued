package dev.flarelog.vstuff.internal.utility;

import com.mojang.datafixers.util.Either;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class DynValVector3d {
    private final Either<Double, String> x;
    private final Either<Double, String> y;
    private final Either<Double, String> z;
}
