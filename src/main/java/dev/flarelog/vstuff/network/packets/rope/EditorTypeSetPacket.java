package dev.flarelog.vstuff.network.packets.rope;

import com.simibubi.create.foundation.networking.SimplePacketBase;
import dev.flarelog.vstuff.content.ropes.editor.RopeEditorItem;
import dev.flarelog.vstuff.content.ropes.style.RopeStyleManager;
import dev.flarelog.vstuff.content.ropes.type.RopeType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public class EditorTypeSetPacket extends SimplePacketBase {
    private final RopeType type;

    public EditorTypeSetPacket(RopeType type) {
        this.type = type;
    }

    public EditorTypeSetPacket(FriendlyByteBuf buf) {
        type = RopeType.CODEC.decode(NbtOps.INSTANCE,buf.readAnySizeNbt()).getOrThrow(false, (sting) -> {}).getFirst();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeNbt((CompoundTag) RopeType.CODEC.encodeStart(NbtOps.INSTANCE, type).getOrThrow(false, (sting) -> {}));
    }

    @Override
    public boolean handle(NetworkEvent.Context context) {
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) return;
            RopeEditorItem item = (RopeEditorItem) sender.getMainHandItem().getItem();
            item.type = type;
        });
        return true;
    }
}
