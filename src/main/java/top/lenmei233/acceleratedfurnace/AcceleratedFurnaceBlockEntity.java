package top.lenmei233.acceleratedfurnace;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 加速熔炉的方块实体。直接复用原版熔炉逻辑（烧炼配方、经验、漏斗、比较器、界面），
 * 只在原版 tick 之后再按阶级补一截烧炼进度。
 *
 * <p>1.20.1 的原版熔炉没有“烧炼速度倍率”钩子：{@code serverTick} 每 tick 只把
 * {@code cookingProgress} 加 1，加满 {@code cookingTotalTime} 才出一件成品，而这两个字段都是
 * 包私有、只能通过 {@code dataAccess} 读写。于是这里每个 tick 先跑一遍原版 {@code serverTick}
 * （燃料、配方、经验、声音全交给原版），再额外推进 {@code (倍率 - 1)} 点进度，
 * 并把进度夹在 {@code 总时长 - 1} 以内，让原版的“进度 == 总时长”判定照常触发。</p>
 *
 * <p>燃料的燃烧时间完全不碰，所以倍率越高，同一份燃料能烧出越多成品。</p>
 */
public class AcceleratedFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
    /** 不足一整点的额外进度，逐 tick 累积，保证 1.2 倍这种小数倍率不丢精度。 */
    private float progressRemainder;

    /** 上一 tick 是否在燃烧，用来只在点火那一下放音效。 */
    private boolean wasLit;

    public AcceleratedFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(AcceleratedFurnaceBlocks.FURNACE_BLOCK_ENTITY.get(), pos, state, RecipeType.SMELTING);
        this.wasLit = state.hasProperty(AbstractFurnaceBlock.LIT) && state.getValue(AbstractFurnaceBlock.LIT);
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

    /** 每 tick 由方块调用：先跑原版熔炉逻辑，再补足加速进度。 */
    public void tickAccelerated(Level level, BlockPos pos, BlockState state) {
        AbstractFurnaceBlockEntity.serverTick(level, pos, state, this);

        // serverTick 可能把 LIT 写回去，状态要重新取
        BlockState currentState = level.getBlockState(pos);
        boolean lit = currentState.getValue(AbstractFurnaceBlock.LIT);
        if (lit && !this.wasLit) {
            playIgniteSound(level, pos);
        }
        this.wasLit = lit;

        if (!lit) {
            this.progressRemainder = 0.0F;
            return;
        }
        accelerateCooking();
    }

    /** 按阶级额外推进烧炼进度。 */
    private void accelerateCooking() {
        float factor = this.getSpeedFactor();
        if (factor <= 1.0F) {
            return;
        }
        int progress = this.dataAccess.get(DATA_COOKING_PROGRESS);
        int total = this.dataAccess.get(DATA_COOKING_TOTAL_TIME);
        if (progress <= 0 || total <= 1) {
            // 空炉 / 刚换上新材料：把攒着的零头清掉，免得带到下一件上
            this.progressRemainder = 0.0F;
            return;
        }

        this.progressRemainder += factor - 1.0F;
        int extra = (int) this.progressRemainder;
        if (extra <= 0) {
            return;
        }
        this.progressRemainder -= extra;

        int boosted = Math.min(progress + extra, total - 1);
        if (boosted > progress) {
            this.dataAccess.set(DATA_COOKING_PROGRESS, boosted);
            this.setChanged();
        }
    }

    /** 高阶熔炉点火时的一下“打火石”声，层数越高越响越低。 */
    private void playIgniteSound(Level level, BlockPos pos) {
        int tier = this.getTier();
        if (tier < 4 || level.getRandom().nextFloat() >= 0.5F) {
            return;
        }
        float volume = 0.25F + tier * 0.02F;
        float pitch = 0.8F + level.getRandom().nextFloat() * 0.15F;
        level.playSound((Player) null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, volume, pitch);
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
}
