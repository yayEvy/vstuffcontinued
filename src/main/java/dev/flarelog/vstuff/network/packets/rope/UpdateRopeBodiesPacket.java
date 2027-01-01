package dev.flarelog.vstuff.network.packets.rope;

import com.simibubi.create.foundation.networking.SimplePacketBase;
import dev.flarelog.vstuff.client.ClientRopeManager;
import dev.flarelog.vstuff.content.ropes.Rope;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;

public class UpdateRopeBodiesPacket extends SimplePacketBase {

    private final int ropeId;
    private final List<Long> bodyIds;
    private final float length;

    public UpdateRopeBodiesPacket(Rope rope) {
        this.ropeId = rope.getRopeId();
        this.bodyIds = rope.getSegmentBodyIds();
        this.length = rope.getLength();
    }

    public UpdateRopeBodiesPacket(FriendlyByteBuf buffer) {
        this.ropeId = buffer.readVarInt();
        int count = buffer.readVarInt();
        this.bodyIds = new ArrayList<>(count);
        for (int i = 0; i < count; i++) bodyIds.add(buffer.readLong());
        this.length = buffer.readFloat();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(ropeId);
        buffer.writeVarInt(bodyIds.size());
        for (long id : bodyIds) buffer.writeLong(id);
        buffer.writeFloat(length);
    }

    @Override
    public boolean handle(NetworkEvent.Context context) {
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientRopeManager.updateBodies(ropeId, bodyIds, length)));
        return true;
    }
}