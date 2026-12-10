package top.lenmei233.acceleratedfurnace;

import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 注册表与注册小工具（NeoForge 1.21.1，官方映射）。 */
public final class ModRegistry {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(GeneratedMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GeneratedMod.MOD_ID);

    private ModRegistry() {
    }

    public static <T extends Item> DeferredItem<T> item(String name, Function<Item.Properties, T> factory,
                                                        Item.Properties properties) {
        return ITEMS.register(name, () -> factory.apply(properties));
    }

    public static <T extends Block> DeferredBlock<T> block(String name, Function<BlockBehaviour.Properties, T> factory,
                                                           BlockBehaviour.Properties properties) {
        return BLOCKS.register(name, () -> factory.apply(properties));
    }

    /** 在模组构造器里调用，把方块与物品注册挂到模组事件总线。 */
    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }
}
