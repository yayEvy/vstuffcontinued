package dev.flarelog.vstuff.internal.rendering;

import com.google.gson.JsonObject;
import dev.flarelog.vstuff.internal.utility.RopeRenderUtils;
import org.jetbrains.annotations.Nullable;

/**
 * Cross-section of a rope, from a style's renderer params:
 * <pre>
 * "shape":  "square" (default), "rect" or "round"
 * "width":  rect/square width in blocks      (default: the ropeThickness config * 1.2)
 * "height": rect height in blocks            (default: same as width)
 * "radius": round radius in blocks           (default: the ropeThickness config * 0.6)
 * "sides":  round only, faces around the rope (default 8)
 * </pre>
 * Sizes left out follow the config, read every frame, so changing it applies without a reload.
 */
public record RopeShape(Kind kind, @Nullable Double width, @Nullable Double height, @Nullable Double radius,
                        int sides) {

    public static RopeShape fromParams(JsonObject params) {
        String shape = params.has("shape") ? params.get("shape").getAsString() : "square";
        Double width = params.has("width") ? params.get("width").getAsDouble() : null;
        Double height = params.has("height") ? params.get("height").getAsDouble() : null;
        Double radius = params.has("radius") ? params.get("radius").getAsDouble() : null;
        int sides = params.has("sides") ? Math.max(3, params.get("sides").getAsInt()) : 8;
        return switch (shape) {
            case "round" -> new RopeShape(Kind.ROUND, null, null, radius, sides);
            case "rect" -> new RopeShape(Kind.RECT, width, height, null, 4);
            case "square" -> new RopeShape(Kind.RECT, width, width, null, 4);
            default -> throw new IllegalArgumentException("Unknown rope shape: " + shape);
        };
    }

    public Double width() {
        return width != null ? width : RopeRenderUtils.getRopeWidth() * 1.2;
    }

    public Double height() {
        return height != null ? height : width();
    }

    public Double radius() {
        return radius != null ? radius : RopeRenderUtils.getRopeWidth() * 0.6;
    }

    /**
     * Half the thickness in the up direction, for things placed on the rope such as knots.
     */
    public double halfThickness() {
        return kind == Kind.ROUND ? radius() : Math.max(width(), height()) / 2;
    }

    public enum Kind {ROUND, RECT}
}