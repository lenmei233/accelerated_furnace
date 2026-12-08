package top.lenmei233.acceleratedfurnace;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 加速熔炉的方块实体。直接复用原版熔炉逻辑（烧炼配方、经验、漏斗、比较器、界面），
 * 只覆写 {@link #getSpeedMultiplier}：原版用它把“配方烧炼时间 ÷ 倍率”，
 * 于是倍率越高烧得越快，而燃料的燃烧时间仍是原版速度——叠得越高越省燃料。
 */
public class AcceleratedFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
    public AcceleratedFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(AcceleratedFurnaceBlocks.FURNACE_BLOCK_ENTITY, pos, state, RecipeType.SMELTING);
    }

    /** 当前方块对应的阶级（1..10）。 */
    public int getTier() {
        BlockState state = this.getBlockState();
        return state.getBlock() instanceof AcceleratedFurnaceBlock furnace ? furnace.getTier() : 1;
    }

    /** 当前方块的烧炼速度倍率。 */
    public float getSpeedFactor() {
        BlockState state = this.getBlockState();
        return state.getBlock() instanceof AcceleratedFurnaceBlock furnace ? furnace.getSpeedFactor() : 1.0F;
    }

    @Override
    protected float getSpeedMultiplier(ServerLevel level, ItemStack fuel) {
        return super.getSpeedMultiplier(level, fuel) * this.getSpeedFactor();
    }

    @Override
    protected Component getDefaultName() {
        // 界面标题跟着语言走：键与方块描述 id 一致（block.accelerated_furnace.accel_furnace_N）
        return Component.translatable(LangKeys.blockName(this.getTier()));
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new FurnaceMenu(containerId, inventory, this, this.dataAccess);
    }

    /**
     * 每次真正烧掉一份燃料时给一点“点火”音效反馈。
     *
     * <p>原版把 {@code consumeFuel} 收成了 private static，覆写不了；{@link #getBurnDuration}
     * 在 serverTick 里恰好只在“燃料被消耗”那一刻调用一次，拿它当钩子等价。</p>
     */
    @Override
    protected int getBurnDuration(ServerLevel level, ItemStack fuel) {
        int duration = super.getBurnDuration(level, fuel);
        int tier = this.getTier();
        if (tier >= 4 && level.getRandom().nextFloat() < 0.5F) {
            float volume = 0.25F + tier * 0.02F;
            float pitch = 0.8F + level.getRandom().nextFloat() * 0.15F;
            level.playSound(null, this.worldPosition, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, volume, pitch);
        }
        return duration;
    }
}
