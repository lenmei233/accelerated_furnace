package top.lenmei233.acceleratedfurnace;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** 十阶加速熔炉的方块、物品与方块实体类型。 */
public final class AcceleratedFurnaceBlocks {
    /** 最高层数（阶）。 */
    public static final int MAX_TIER = 10;

    /** 第 1 阶到第 10 阶，下标 0 对应第 1 阶。 */
    public static final List<AcceleratedFurnaceBlock> FURNACES = new ArrayList<>(MAX_TIER);
    public static final List<Item> FURNACE_ITEMS = new ArrayList<>(MAX_TIER);

    /** 十阶共用同一个方块实体类型，在 {@link #init()} 里注册。 */
    public static BlockEntityType<AcceleratedFurnaceBlockEntity> FURNACE_BLOCK_ENTITY;

    private AcceleratedFurnaceBlocks() {
    }

    /** 在 {@code onInitialize} 里调用一次：注册十个方块与物品，再注册共用的方块实体类型。 */
    public static void init() {
        if (!FURNACES.isEmpty()) {
            return;
        }

        for (int tier = 1; tier <= MAX_TIER; tier++) {
            final int furnaceTier = tier;
            final String name = "accel_furnace_" + tier;
            AcceleratedFurnaceBlock block = ModRegistry.block(name,
                    properties -> new AcceleratedFurnaceBlock(furnaceTier, properties),
                    blockProperties());
            Item item = ModRegistry.item(name,
                    properties -> new AcceleratedFurnaceItem(block, furnaceTier, properties),
                    itemProperties(furnaceTier));
            FURNACES.add(block);
            FURNACE_ITEMS.add(item);
        }

        FURNACE_BLOCK_ENTITY = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, ModRegistry.id("accel_furnace")),
                FabricBlockEntityTypeBuilder
                        .create(AcceleratedFurnaceBlockEntity::new, FURNACES.toArray(new AcceleratedFurnaceBlock[0]))
                        .build());
    }

    private static BlockBehaviour.Properties blockProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(3.5F)
                .sound(SoundType.STONE)
                .lightLevel(state -> state.getValue(AcceleratedFurnaceBlock.LIT) ? 13 : 0);
    }

    private static Item.Properties itemProperties(int tier) {
        Item.Properties properties = new Item.Properties().useBlockDescriptionPrefix();
        if (tier >= 8) {
            properties = properties.rarity(Rarity.RARE);
        }
        if (tier >= MAX_TIER) {
            properties = properties.rarity(Rarity.EPIC);
        }
        return properties;
    }
}
