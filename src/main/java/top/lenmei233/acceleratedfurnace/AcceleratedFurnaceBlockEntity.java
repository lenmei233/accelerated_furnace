package top.lenmei233.acceleratedfurnace;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 加速熔炉的方块实体。直接复用原版熔炉逻辑（烧炼配方、经验、漏斗、比较器、界面），
 * 原版 1.21.1 的 serverTick 里“燃料燃烧”和“烧炼进度”耦合在同一个静态方法中，
 * 所以这里每 tick 先跑一遍原版逻辑（燃料按原速烧），再按阶级倍率追加
 * (倍率 - 1) 份纯烧炼进度——不额外烧燃料，叠得越高越省燃料。
 *
 * <p>追加进度通过父类的 {@code dataAccess}（保护字段，ContainerData 的 get/set
 * 直接读写原版的 litTime/cookingProgress/cookingTotalTime 等私有状态）落到原版
 * 的 NBT 持久化和界面同步上，行为与原版熔炉完全兼容。</p>
 */
public class AcceleratedFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
    /** 每 tick 超出整数部分的额外进度累积器（不落 NBT，误差可忽略）。 */
    private float extraProgressCarry = 0.0F;

    public AcceleratedFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(AcceleratedFurnaceBlocks.FURNACE_BLOCK_ENTITY.get(), pos, state, RecipeType.SMELTING);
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
    protected Component getDefaultName() {
        // 界面标题跟着语言走：键与方块描述 id 一致（block.accelerated_furnace.accel_furnace_N）
        return Component.translatable(LangKeys.blockName(this.getTier()));
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new FurnaceMenu(containerId, inventory, this, this.dataAccess);
    }

    /**
     * 加速熔炉的服务端 tick：原版一 tick + 额外烧炼进度 + 点火音效反馈。
     * 由 {@link AcceleratedFurnaceBlock#getTicker} 调用。
     */
    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, AcceleratedFurnaceBlockEntity furnace) {
        ContainerData data = furnace.dataAccess;
        boolean wasLitBefore = data.get(DATA_LIT_TIME) > 0;

        // 原版熔炉逻辑：燃料消耗、点火、1 份进度、完成烧炼、LIT 方块状态同步、NBT 标记
        AbstractFurnaceBlockEntity.serverTick(level, pos, state, furnace);

        boolean isLitNow = data.get(DATA_LIT_TIME) > 0;
        int tier = furnace.getTier();

        // 点火反馈：4 阶及以上，每当一批新燃料开始燃烧时播一段打火石音效
        // （对应新版本原版的 consumeFuel 覆写点）
        if (!wasLitBefore && isLitNow && tier >= 4 && level.getRandom().nextFloat() < 0.5F) {
            float volume = 0.25F + tier * 0.02F;
            float pitch = 0.8F + level.getRandom().nextFloat() * 0.15F;
            level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, volume, pitch);
        }

        float factor = furnace.getSpeedFactor();
        if (!isLitNow || factor <= 1.0F) {
            return;
        }

        // 追加 (倍率 - 1) 份烧炼进度：只推进烧炼，不推进燃料燃烧
        furnace.extraProgressCarry += factor - 1.0F;
        int extra = (int) furnace.extraProgressCarry;
        if (extra <= 0) {
            return;
        }
        furnace.extraProgressCarry -= extra;

        RegistryAccess registryAccess = level.registryAccess();
        int stackLimit = furnace.getMaxStackSize();
        NonNullList<ItemStack> items = furnace.items;

        Optional<RecipeHolder<SmeltingRecipe>> first = currentRecipe(level, furnace);
        if (first.isEmpty() || !canBurn(registryAccess, first.get(), items, stackLimit, furnace)) {
            return;
        }
        RecipeHolder<SmeltingRecipe> recipeHolder = first.get();

        int progress = data.get(DATA_COOKING_PROGRESS) + extra;
        int total = Math.max(1, data.get(DATA_COOKING_TOTAL_TIME));
        boolean changed = false;
        while (progress >= total) {
            progress -= total;
            if (burn(registryAccess, recipeHolder, items, stackLimit, furnace)) {
                furnace.setRecipeUsed(recipeHolder);
            }
            changed = true;
            Optional<RecipeHolder<SmeltingRecipe>> next = currentRecipe(level, furnace);
            if (next.isEmpty()) {
                progress = 0;
                break;
            }
            recipeHolder = next.get();
            total = Math.max(1, recipeHolder.value().getCookingTime());
            if (!canBurn(registryAccess, recipeHolder, items, stackLimit, furnace)) {
                progress = 0;
                break;
            }
        }

        data.set(DATA_COOKING_PROGRESS, progress);
        data.set(DATA_COOKING_TOTAL_TIME, total);
        furnace.setChanged();
    }

    /** 当前炉料的熔炼配方（与原版 quickCheck 等价的直连查询）。 */
    private static Optional<RecipeHolder<SmeltingRecipe>> currentRecipe(ServerLevel level, AbstractFurnaceBlockEntity furnace) {
        ItemStack input = furnace.getItem(0);
        if (input.isEmpty()) {
            return Optional.empty();
        }
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), level);
    }

    /** 复刻原版 canBurn：产物槽还能不能放下一份产物。 */
    private static boolean canBurn(RegistryAccess registryAccess, RecipeHolder<SmeltingRecipe> recipeHolder,
                                   NonNullList<ItemStack> items, int stackLimit, AbstractFurnaceBlockEntity furnace) {
        if (items.get(0).isEmpty()) {
            return false;
        }
        ItemStack result = recipeHolder.value().assemble(new SingleRecipeInput(furnace.getItem(0)), registryAccess);
        if (result.isEmpty()) {
            return false;
        }
        ItemStack current = items.get(2);
        if (current.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(current, result)) {
            return false;
        }
        return current.getCount() + result.getCount() <= stackLimit && current.getCount() + result.getCount() <= current.getMaxStackSize()
                || current.getCount() + result.getCount() <= result.getMaxStackSize();
    }

    /** 复刻原版 burn：把一份产物放进产物槽并消耗一个炉料（含海绵→桶装水的原版特判）。 */
    private static boolean burn(RegistryAccess registryAccess, RecipeHolder<SmeltingRecipe> recipeHolder,
                                NonNullList<ItemStack> items, int stackLimit, AbstractFurnaceBlockEntity furnace) {
        ItemStack input = items.get(0);
        ItemStack result = recipeHolder.value().assemble(new SingleRecipeInput(furnace.getItem(0)), registryAccess);
        ItemStack output = items.get(2);
        if (output.isEmpty()) {
            items.set(2, result.copy());
        } else if (ItemStack.isSameItemSameComponents(output, result)) {
            output.grow(result.getCount());
        }
        if (input.is(Blocks.WET_SPONGE.asItem()) && !items.get(1).isEmpty() && items.get(1).is(Items.BUCKET)) {
            items.set(1, new ItemStack(Items.WATER_BUCKET));
        }
        input.shrink(1);
        return true;
    }
}
