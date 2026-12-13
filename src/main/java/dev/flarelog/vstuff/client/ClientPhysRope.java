package dev.flarelog.vstuff.client;

import dev.flarelog.vstuff.content.ropes.data.LocalPosAndBodyId;
import dev.flarelog.vstuff.content.ropes.type.RopeType;
import net.minecraft.resources.ResourceKey;
import org.joml.Vector3d;
import dev.flarelog.vstuff.content.ropes.style.RopeStyle;
import dev.flarelog.vstuff.content.ropes.data.RopeSegment;

import java.util.List;

public record ClientPhysRope(Integer id, LocalPosAndBodyId pos0, LocalPosAndBodyId pos1, List<RopeSegment> segments, ResourceKey<RopeStyle> styleKey, RopeType type) {
    // the fuck you
}
