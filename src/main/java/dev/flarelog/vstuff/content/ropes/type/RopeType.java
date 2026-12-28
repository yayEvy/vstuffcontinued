package dev.flarelog.vstuff.content.ropes.type;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.flarelog.vstuff.VStuff;
import dev.flarelog.vstuff.content.ropes.type.data.ExpressionParser;
import dev.flarelog.vstuff.content.ropes.type.data.JointValuesContext;
import dev.flarelog.vstuff.internal.utility.CodecUtil;
import org.apache.commons.jexl3.JexlContext;
import org.apache.commons.jexl3.MapContext;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.bodies.VsBodyDefaults;
import org.valkyrienskies.core.api.bodies.shape.BodyShapeData;
import org.valkyrienskies.core.internal.joints.VSJoint;
import org.valkyrienskies.core.internal.joints.VSJointPose;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@SuppressWarnings("unused")
public record RopeType(List<ObjectNode> endJoints, List<ObjectNode> connectingJoints, BodyData bodyData, double sag,
                       boolean selfCollision, Optional<RopeStrength> strength) {

    public static final Codec<RopeType> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            CodecUtil.OBJECT_NODE.comapFlatMap(RopeType::validateJoint, Function.identity())
                    .listOf().fieldOf("endJoints").forGetter(RopeType::endJoints),
            CodecUtil.OBJECT_NODE.comapFlatMap(RopeType::validateJoint, Function.identity())
                    .listOf().fieldOf("connectingJoints").forGetter(RopeType::connectingJoints),
            BodyData.CODEC.fieldOf("bodyData").forGetter(RopeType::bodyData),
            Codec.DOUBLE.fieldOf("sag").forGetter(RopeType::sag),
            Codec.BOOL.fieldOf("selfCollision").forGetter(RopeType::selfCollision),
            RopeStrength.CODEC.optionalFieldOf("strength").forGetter(RopeType::strength)
    ).apply(instance, RopeType::new));

    public static RopeType create(Object joint, BodyData bodyData, double sag, boolean selfCollision) {
        return create(joint, joint, bodyData, sag, selfCollision);
    }

    public static RopeType create(Object endJoint, Object connectingJoint, BodyData bodyData, double sag, boolean selfCollision) {
        return new RopeType(
                List.of(VStuff.getOrCreateMapper().valueToTree(endJoint)),
                List.of(VStuff.getOrCreateMapper().valueToTree(connectingJoint)),
                bodyData,
                sag,
                selfCollision,
                Optional.empty()
        );
    }

    public RopeType withStrength(RopeStrength strength) {
        return new RopeType(endJoints, connectingJoints, bodyData, sag, selfCollision, Optional.of(strength));
    }

    private static DataResult<ObjectNode> validateJoint(ObjectNode n) {
        try {
            ExpressionParser.parseTree(n.deepCopy(), new MapContext(JointValuesContext.SAMPLE.toMap()));
            return DataResult.success(n);
        } catch (Exception e) {
            return DataResult.error(() -> "A joint definition is cooked: " + e.getMessage());
        }
    }

    /**
     * End joints always have the anchor on side 0 and the rope body on side 1
     * jointOffset0 is the anchor offset, in ship or world axes. jointOffset1 is the body offset, in body axes,
     * written for the start of the rope.
     *
     * @param mirror      the body on side 1 faces the other way (far end of the rope): its offset is rotated 180° about Y
     * @param bothAnchors side 1 is also an anchor (one-segment rope): the anchor offset goes on both sides, no body offset
     */
    public List<VSJoint> getEndJointsWith(Long shipId0, VSJointPose pose0, Long shipId1, VSJointPose pose1,
                                          JointValuesContext ctx, boolean mirror, boolean bothAnchors) {
        return endJoints.stream().map(o -> getJointWith(o, shipId0, pose0, shipId1, pose1, ctx, true, mirror, bothAnchors)).toList();
    }

    public List<VSJoint> getConnectingJointsWith(Long shipId0, VSJointPose pose0, Long shipId1, VSJointPose pose1,
                                                 JointValuesContext ctx) {
        return connectingJoints.stream().map(o -> getJointWith(o, shipId0, pose0, shipId1, pose1, ctx, false, false, false)).toList();
    }

    private static VSJoint getJointWith(ObjectNode value, Long shipId0, VSJointPose pose0, Long shipId1, VSJointPose pose1,
                                        JointValuesContext ctx, boolean end, boolean mirror, boolean bothAnchors) {
        ObjectNode tree = ExpressionParser.parseTree(value.deepCopy(), new MapContext(ctx.toMap()));
        ObjectMapper mapper = VStuff.getOrCreateMapper();

        Vector3d offset0 = mapper.convertValue(tree.remove("jointOffset0"), Vector3d.class);
        Vector3d offset1 = mapper.convertValue(tree.remove("jointOffset1"), Vector3d.class);

        // End joints: offset0 is the anchor offset (ship or world axes), offset1 is the body offset (body axes).
        // Connecting joints: both are body offsets.
        if (offset0 != null) {
            pose0 = shifted(pose0, offset0);
            if (end && bothAnchors) pose1 = shifted(pose1, offset0); // both sides are anchors
        }
        if (offset1 != null && !(end && bothAnchors)) {
            // The far end's body faces the other way: rotate the offset 180° about the body's up axis.
            Vector3d o = mirror ? new Vector3d(-offset1.x, offset1.y, -offset1.z) : offset1;
            pose1 = shifted(pose1, o);
        }

        tree.put("shipId0", shipId0);
        tree.set("pose0", mapper.valueToTree(pose0));
        tree.put("shipId1", shipId1);
        tree.set("pose1", mapper.valueToTree(pose1));

        return mapper.convertValue(tree, VSJoint.class);
    }

    private static VSJointPose shifted(VSJointPose pose, Vector3d by) {
        return new VSJointPose(pose.getPos().add(by, new Vector3d()), pose.getRot());
    }

    public record BodyData(ObjectNode shape, double mass, Vector3d orientation, double staticFriction, double dynamicFriction, double restitution) {
        public static final Codec<BodyData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                CodecUtil.OBJECT_NODE.comapFlatMap(BodyData::validateShape, Function.identity()).fieldOf("shape").forGetter(BodyData::shape),
                Codec.DOUBLE.fieldOf("mass").forGetter(BodyData::mass),
                CodecUtil.VECTOR3D.optionalFieldOf("orientation", new Vector3d(0, 1, 0)).forGetter(BodyData::orientation),
                Codec.DOUBLE.optionalFieldOf("staticFriction", VsBodyDefaults.DEFAULT_STATIC_FRICTION_COEFFICIENT).forGetter(BodyData::staticFriction),
                Codec.DOUBLE.optionalFieldOf("dynamicFriction", VsBodyDefaults.DEFAULT_DYNAMIC_FRICTION_COEFFICIENT).forGetter(BodyData::dynamicFriction),
                Codec.DOUBLE.optionalFieldOf("restitution", VsBodyDefaults.DEFAULT_RESTITUTION_COEFFICIENT).forGetter(BodyData::restitution)
        ).apply(instance, BodyData::new));

        public static BodyData create(Object shapeData, double mass, @Nullable Vector3d orientation, double staticFriction, double dynamicFriction, double restitution) {
            return new BodyData(
                    VStuff.getOrCreateMapper().valueToTree(shapeData),
                    mass,
                    orientation,
                    staticFriction,
                    dynamicFriction,
                    restitution
            );
        }

        public BodyData {
            orientation = (orientation == null || orientation.lengthSquared() < 1e-12)
                    ? new Vector3d(0, 1, 0)
                    : new Vector3d(orientation).normalize();
        }

        public BodyShapeData getShape(JexlContext context) {
            ObjectNode shapeTree = shape.deepCopy();
            ExpressionParser.parseTree(shapeTree, context);
            return VStuff.getOrCreateMapper().convertValue(shapeTree, BodyShapeData.class);
        }

        private static DataResult<ObjectNode> validateShape(ObjectNode shape) {
            try {
                ObjectNode tree = shape.deepCopy();
                ExpressionParser.parseTree(tree, new MapContext(JointValuesContext.SAMPLE.toMap()));
                VStuff.getOrCreateMapper().convertValue(tree, BodyShapeData.class);
                return DataResult.success(shape);
            } catch (Exception e) {
                return DataResult.error(() -> "Invalid body shape: " + e.getMessage());
            }
        }
    }

}
