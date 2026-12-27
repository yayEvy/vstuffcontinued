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

@Setter
@Getter
public class TensionHandler {

    private volatile float maxTension = 0;
    private List<RopeSegment> tensionSegs = null;
    private double[] prevStretch = new double[0];
    private int[] overloadTicks = new int[0];
    private volatile boolean breaking = false;
    
    public TensionHandler() {
    }

    public boolean checkTension(VsiPhysLevel level, double dt, ServerLevel serverLevel, RopeManager manager, Rope rope) {
        RopeStrength strength = rope.getType().strength().orElse(null);
        if (strength == null) return false;

        List<RopeSegment> segs = rope.getSegments(); // read once: inserts and removes swap the list
        int n = segs.size();
        if (segs != tensionSegs) {
            // Bodies were added or removed, so segment indices moved. Start the history over.
            tensionSegs = segs;
            prevStretch = new double[n];
            overloadTicks = new int[n];
        }

        float max = 0;
        for (int i = 0; i < n; i++) {
            RopeSegment s = segs.get(i);
            Vector3d p0 = physWorldPos(level, s.pos0());
            Vector3d p1 = physWorldPos(level, s.pos1());
            if (p0 == null || p1 == null) { // a body isn't in the physics world yet
                overloadTicks[i] = 0;
                continue;
            }

            // Rest length between the two points rope segment joins. End segments run anchor to body centre and use
            // the end length; links run centre to centre and use maxDistance. For capsules joined at the tips rope is
            // still centre to centre: half a capsule + slack + half a capsule = maxDistance.
            JointValuesContext ctx = rope.contextFor(i, n);
            double rest = (i == 0 || i == n - 1) ? ctx.endLength() : ctx.maxDistance();

            double stretch = p0.distance(p1) - rest;
            double rate = dt > 0 ? (stretch - prevStretch[i]) / dt : 0;
            prevStretch[i] = stretch;

            double tension = strength.tension(stretch, rate);
            max = (float) Math.max(max, tension);

            overloadTicks[i] = tension > strength.breakTension() ? overloadTicks[i] + 1 : 0;
            if (overloadTicks[i] >= strength.breakTicks()) {
                breaking = true;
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
