package dev.flarelog.vstuff.content.ropes.type;

import dev.flarelog.vstuff.content.ropes.VStuffRopeTypes;

import java.util.Map;

/**
 * @param maxDistance It is spacing * (1 + SAG_FACTOR) where spacing is the gap between the bodies and sag factor is taken from {@link RopeType#sag()}
 * @param segments Number of segments in the rope
 * @param sag Sag factor of the rope type
 */
public record JointValuesContext(float maxDistance, int segments, double sag) {
    public static final JointValuesContext SAMPLE = create(1,  1, VStuffRopeTypes.SAG_FACTOR);

    public static JointValuesContext create(float maxDistance, int segments, double sag) {
        return new JointValuesContext(
                maxDistance,
                segments,
                sag
        );
    }


    public Map<String, Object> toMap() {
        return Map.of(
                "maxDistance", maxDistance,
                "segments", segments,
                "sag", sag
        );
    }
}