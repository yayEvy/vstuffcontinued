package dev.flarelog.vstuff.content.ropes.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * {@code T = stiffness * stretch + damping * stretchRate}
 *
 * @param breakTension tension above which the segment counts as overloaded
 * @param stiffness
 * @param damping
 * @param breakTicks
 */
public record RopeStrength(double breakTension, double stiffness, double damping, int breakTicks) {

    public static final Codec<RopeStrength> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.DOUBLE.fieldOf("breakTension").forGetter(RopeStrength::breakTension),
            Codec.DOUBLE.fieldOf("stiffness").forGetter(RopeStrength::stiffness),
            Codec.DOUBLE.optionalFieldOf("damping", 0d).forGetter(RopeStrength::damping),
            Codec.INT.optionalFieldOf("breakTicks", 4).forGetter(RopeStrength::breakTicks)
    ).apply(instance, RopeStrength::new));

    /**
     * Tension for a segment stretched {@code stretch} blocks past rest, stretching at {@code stretchRate} blocks/s.
     */
    public double tension(double stretch, double stretchRate) {
        if (stretch <= 0) return 0;
        return Math.max(0, stiffness * stretch + damping * stretchRate);
    }
}
