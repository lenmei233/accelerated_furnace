package top.lenmei233.acceleratedfurnace;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

/**
 * 加速熔炉：可堆叠十阶的熔炉。
 *
 * <p>核心思路：方块实体直接继承原版 {@code AbstractFurnaceBlockEntity}，只覆写燃料的
 * “燃烧加成倍率”，于是原版熔炉的烧炼配方、经验、漏斗、比较器、界面全部保留，
 * 而每阶多 20% 的烧炼速度，燃料燃烧速度不变（越叠越省燃料）。</p>
 */
public final class GeneratedMod implements ModInitializer {
    public static final String MOD_ID = "accelerated_furnace";

    /**
     * 原版「功能方块」标签的注册键。
     *
     * <p>26.x 里 {@code CreativeModeTabs} 的标签字段不再对外暴露，只能自己按同样的
     * 命名空间与路径重建一个等价的键，事件按 {@link ResourceKey#equals} 匹配。</p>
     */
    public static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("functional_blocks"));

    @Override
    public void onInitialize() {
        AcceleratedFurnaceBlocks.init();
        CreativeModeTabEvents.modifyOutputEvent(FUNCTIONAL_BLOCKS).register(output -> {
            for (Item item : AcceleratedFurnaceBlocks.FURNACE_ITEMS) {
                output.accept(item);
            }
        });
    }
}
