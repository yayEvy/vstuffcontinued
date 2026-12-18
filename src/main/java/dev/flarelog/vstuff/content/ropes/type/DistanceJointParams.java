package dev.flarelog.vstuff.content.ropes.type;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ser.BeanSerializerBuilder;
import com.mojang.datafixers.util.Either;
import dev.flarelog.vstuff.internal.utility.DynValVector3d;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.joml.Vector3d;
import org.valkyrienskies.core.internal.joints.VSJoint;
import org.valkyrienskies.core.internal.joints.VSJointMaxForceTorque;

import java.util.Calendar;

@Builder
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DistanceJointParams {
    private final VSJointMaxForceTorque maxForceTorque;
    @Builder.Default private final Double compliance = VSJoint.DEFAULT_COMPLIANCE;

    private final DynValVector3d jointOffset0;
    private final DynValVector3d jointOffset1;

    private final Float minDistance;
    private final Either<Float, String> maxDistance;
    private final Float tolerance;
    private final Float stiffness;
    private final Float damping;
    private final String type = "distance";
}
