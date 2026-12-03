package dev.flarelog.vstuff.content.ropes.editor;

import dev.flarelog.vstuff.client.ClientPhysRope;
import dev.flarelog.vstuff.content.ropes.Rope;
import dev.flarelog.vstuff.content.ropes.RopeItem;
import dev.flarelog.vstuff.content.ropes.type.RopeType;
import dev.jcm.arbor.renderer.ScreenUIRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import dev.flarelog.vstuff.VStuff;
import dev.flarelog.vstuff.internal.utility.RopeUtil;

public class RopeEditorItem extends RopeItem {
    public RopeType type;

    public RopeEditorItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (!(level instanceof ClientLevel clientLevel)) return InteractionResultHolder.pass(stack);

        Minecraft.getInstance().setScreen(new ScreenUIRenderer(new EditorUI(), true));

        return InteractionResultHolder.success(stack); // unimplemented feature of doom and despair
    }

    @Override
    protected RopeType getType(ServerLevel level) {
        return this.type;
    }

    @Override
    public boolean isFoil(ItemStack pStack) {
        return true;
    }
}
