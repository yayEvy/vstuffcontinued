package dev.flarelog.vstuff.content.ropes.type.data;

import dev.flarelog.vstuff.content.ropes.VStuffRopeTypes;

import java.util.Map;

public record JointValuesContext(float spacing, float maxDistance, int segments, double sag, float endLength) {

    public static final JointValuesContext SAMPLE = of(1f, 1, VStuffRopeTypes.SAG_FACTOR, 1.1f);

    public static JointValuesContext of(float spacing, int segments, double sag, float endLength) {
        return new JointValuesContext(spacing, (float) (spacing * (1 + sag)), segments, sag, endLength);
    }

    public Map<String, Object> toMap() {
        return Map.of("spacing", spacing, "maxDistance", maxDistance, "segments", segments,
                "sag", sag, "endLength", endLength);
    }
}