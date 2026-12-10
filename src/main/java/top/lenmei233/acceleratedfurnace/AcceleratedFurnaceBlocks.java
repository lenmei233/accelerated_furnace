package top.lenmei233.acceleratedfurnace;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 十阶加速熔炉的方块、物品与方块实体类型。 */
public final class AcceleratedFurnaceBlocks {
    /** 最高层数（阶）。 */
    public static final int MAX_TIER = 10;

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, GeneratedMod.MOD_ID);

    /** 第 1 阶到第 10 阶，下标 0 对应第 1 阶。 */
    public static final List<DeferredBlock<AcceleratedFurnaceBlock>> FURNACES = new ArrayList<>(MAX_TIER);
    public static final List<DeferredItem<? extends Item>> FURNACE_ITEMS = new ArrayList<>(MAX_TIER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AcceleratedFurnaceBlockEntity>> FURNACE_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("accel_furnace",
                    () -> BlockEntityType.Builder.of(AcceleratedFurnaceBlockEntity::new, validBlocks())
                            .build(null));

    static {
        for (int tier = 1; tier <= MAX_TIER; tier++) {
            final int furnaceTier = tier;
            final String name = "accel_furnace_" + tier;
            DeferredBlock<AcceleratedFurnaceBlock> block = ModRegistry.block(name,
                    properties -> new AcceleratedFurnaceBlock(furnaceTier, properties),
                    blockProperties());
            DeferredItem<AcceleratedFurnaceItem> item = ModRegistry.item(name,
                    properties -> new AcceleratedFurnaceItem(block.get(), furnaceTier, properties),
                    itemProperties(furnaceTier));
            FURNACES.add(block);
            FURNACE_ITEMS.add(item);
        }
    }

    private AcceleratedFurnaceBlocks() {
    }

    private static Block[] validBlocks() {
        return FURNACES.stream().map(DeferredBlock::get).toArray(Block[]::new);
    }

    private static BlockBehaviour.Properties blockProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(3.5F)
                .sound(SoundType.STONE)
                .lightLevel(state -> state.getValue(AcceleratedFurnaceBlock.LIT) ? 13 : 0);
    }

    private static Item.Properties itemProperties(int tier) {
        Item.Properties properties = new Item.Properties();
        if (tier >= 8) {
            properties = properties.rarity(Rarity.RARE);
        }
        if (tier >= MAX_TIER) {
            properties = properties.rarity(Rarity.EPIC);
        }
        return properties;
    }

    /** 在模组构造器里调用。 */
    public static void register(IEventBus modBus) {
        BLOCK_ENTITY_TYPES.register(modBus);
    }
}
