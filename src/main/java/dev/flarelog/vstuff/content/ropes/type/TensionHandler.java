package dev.flarelog.vstuff.content.ropes.type;

import dev.flarelog.vstuff.content.ropes.Rope;
import dev.flarelog.vstuff.content.ropes.RopeManager;
import dev.flarelog.vstuff.content.ropes.data.RopeSegment;
import dev.flarelog.vstuff.content.ropes.type.data.JointValuesContext;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.level.ServerLevel;
import org.joml.Vector3d;
import org.valkyrienskies.core.internal.world.VsiPhysLevel;

import java.util.List;

import static dev.flarelog.vstuff.internal.utility.RopeUtil.physWorldPos;

/**
 * Per rope handler for snappy snappy.
 */
@Setter
@Getter
public class TensionHandler {

    private volatile float maxTension = 0;
    
    public TensionHandler() {
    }

    public boolean checkTension(VsiPhysLevel level, double dt, ServerLevel serverLevel, RopeManager manager, Rope rope) {
        RopeStrength strength = rope.getType().strength().orElse(null);
        if (strength == null) return false;

        List<RopeSegment> segs = rope.getSegments();
        int n = segs.size();

        float max = 0;
        for (int i = 0; i < n; i++) {
            RopeSegment s = segs.get(i);
            Vector3d p0 = physWorldPos(level, s.pos0());
            Vector3d p1 = physWorldPos(level, s.pos1());
            if (p0 == null || p1 == null) {
                s.overloadTicks(0);
                continue;
            }

            JointValuesContext ctx = rope.contextFor(i, n);
            double rest = (i == 0 || i == n - 1) ? ctx.endLength() : ctx.maxDistance();

            double stretch = p0.distance(p1) - rest;
            double rate = dt > 0 ? (stretch - s.prevStretch()) / dt : 0;
            s.prevStretch(stretch);

            double tension = strength.tension(stretch, rate);
            max = (float) Math.max(max, tension);

            s.overloadTicks(tension > strength.breakTension() ? s.overloadTicks() + 1 : 0);
            if (s.overloadTicks() >= strength.breakTicks()) {
                rope.setBreaking(true);
                maxTension = (float) tension;
                Vector3d at = p0.lerp(p1, 0.5);
                serverLevel.getServer().execute(() -> manager.breakRope(rope, at));
                return true;
            }
        }
        maxTension = max;
        return false;
    }

}
