package top.lenmei233.acceleratedfurnace;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/**
 * 加速熔炉：可堆叠十阶的熔炉（NeoForge 1.21.1）。
 *
 * <p>核心思路：方块实体直接继承原版 {@code AbstractFurnaceBlockEntity}，烧炼配方、经验、
 * 漏斗、比较器、界面全部保留；每tick在原版逻辑之外追加 (倍率 - 1) 份烧炼进度，
 * 于是每阶多 20% 的烧炼速度，而燃料燃烧速度不变（越叠越省燃料）。</p>
 */
@Mod(GeneratedMod.MOD_ID)
public final class GeneratedMod {
    public static final String MOD_ID = "accelerated_furnace";

    public GeneratedMod(IEventBus modEventBus) {
        ModRegistry.register(modEventBus);
        AcceleratedFurnaceBlocks.register(modEventBus);
        modEventBus.addListener(GeneratedMod::addCreativeTabItems);
    }

    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            for (int i = 0; i < AcceleratedFurnaceBlocks.MAX_TIER; i++) {
                event.accept(new ItemStack(AcceleratedFurnaceBlocks.FURNACE_ITEMS.get(i).get()));
            }
        }
    }
}
