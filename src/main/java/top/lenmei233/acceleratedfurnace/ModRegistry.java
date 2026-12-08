package top.lenmei233.acceleratedfurnace;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** 注册表与注册小工具。Fabric 26.x 要求构造前带上注册键（setId）。 */
public final class ModRegistry {
    private ModRegistry() {
    }

    /** 本模组命名空间下的标识符。 */
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(GeneratedMod.MOD_ID, path);
    }

    public static <T extends Item> T item(String name, Function<Item.Properties, T> factory,
                                          Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    public static <T extends Block> T block(String name, Function<BlockBehaviour.Properties, T> factory,
                                            BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }
}
