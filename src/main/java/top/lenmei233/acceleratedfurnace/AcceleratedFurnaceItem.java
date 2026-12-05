package top.lenmei233.acceleratedfurnace;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

/** 带阶层说明的方块物品：显示速度加成与堆叠进度。 */
public class AcceleratedFurnaceItem extends BlockItem {
    private final int tier;

    public AcceleratedFurnaceItem(Block block, int tier, Item.Properties properties) {
        super(block, properties);
        this.tier = tier;
    }

    public int getTier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        int percent = Math.round(AcceleratedFurnaceBlock.SPEED_PER_TIER * tier * 100.0F);
        tooltip.accept(Component.translatable(LangKeys.TOOLTIP_SPEED, percent)
                .withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable(LangKeys.TOOLTIP_STACK, tier, AcceleratedFurnaceBlocks.MAX_TIER)
                .withStyle(ChatFormatting.GRAY));
        if (tier >= AcceleratedFurnaceBlocks.MAX_TIER) {
            tooltip.accept(Component.translatable(LangKeys.TOOLTIP_MAX)
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            tooltip.accept(Component.translatable(LangKeys.TOOLTIP_COMBINE)
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
