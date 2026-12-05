package top.lenmei233.acceleratedfurnace;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegistryObject;

/**
 * 加速熔炉：可堆叠十阶的熔炉。
 *
 * <p>核心思路：方块实体直接继承原版 {@code AbstractFurnaceBlockEntity}，原版熔炉的烧炼配方、
 * 经验、漏斗、比较器、界面全部保留；每阶多 20% 的烧炼速度，燃料燃烧速度不变
 * （越叠越省燃料）。</p>
 */
@Mod(GeneratedMod.MOD_ID)
public final class GeneratedMod {
    public static final String MOD_ID = "accelerated_furnace";

    public GeneratedMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistry.register(modBus);
        AcceleratedFurnaceBlocks.register(modBus);
        modBus.addListener(GeneratedMod::addCreativeTabItems);
    }

    /** 把十阶熔炉放进原版的「功能方块」创造栏。 */
    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            for (RegistryObject<Item> item : AcceleratedFurnaceBlocks.FURNACE_ITEMS) {
                event.accept(item);
            }
        }
    }
}
