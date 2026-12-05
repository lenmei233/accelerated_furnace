package top.lenmei233.acceleratedfurnace;

import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 注册表与注册小工具。Forge 26.x 要求构造前带上注册键（setId）。 */
public final class ModRegistry {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, GeneratedMod.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GeneratedMod.MOD_ID);

    private ModRegistry() {
    }

    public static <T extends Item> RegistryObject<T> item(String name, Function<Item.Properties, T> factory,
                                                          Item.Properties properties) {
        return ITEMS.register(name, () -> factory.apply(properties.setId(ITEMS.key(name))));
    }

    public static <T extends Block> RegistryObject<T> block(String name, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        return BLOCKS.register(name, () -> factory.apply(properties.setId(BLOCKS.key(name))));
    }

    public static void register(BusGroup modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }
}
