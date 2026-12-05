package top.lenmei233.acceleratedfurnace;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * 加速熔炉：可堆叠十阶的熔炉。
 *
 * <p>核心思路：方块实体直接继承原版 {@code AbstractFurnaceBlockEntity}，只覆写燃料的
 * “燃烧加成倍率”，于是原版熔炉的烧炼配方、经验、漏斗、比较器、界面全部保留，
 * 而每阶多 20% 的烧炼速度，燃料燃烧速度不变（越叠越省燃料）。</p>
 */
@Mod(GeneratedMod.MOD_ID)
public final class GeneratedMod {
    public static final String MOD_ID = "accelerated_furnace";

    public GeneratedMod(FMLJavaModLoadingContext context) {
        ModRegistry.register(context.getModBusGroup());
        AcceleratedFurnaceBlocks.register(context.getModBusGroup());
        BuildCreativeModeTabContentsEvent.BUS.addListener(GeneratedMod::addCreativeTabItems);
    }

    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            for (int i = 0; i < AcceleratedFurnaceBlocks.MAX_TIER; i++) {
                event.accept(AcceleratedFurnaceBlocks.FURNACE_ITEMS.get(i));
            }
        }
    }
}
