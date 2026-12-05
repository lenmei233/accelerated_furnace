package top.lenmei233.acceleratedfurnace;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 十阶加速熔炉的方块、物品与方块实体类型。 */
public final class AcceleratedFurnaceBlocks {
    /** 最高层数（阶）。 */
    public static final int MAX_TIER = 10;

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GeneratedMod.MOD_ID);

    /** 第 1 阶到第 10 阶，下标 0 对应第 1 阶。 */
    public static final List<RegistryObject<AcceleratedFurnaceBlock>> FURNACES = new ArrayList<>(MAX_TIER);
    public static final List<RegistryObject<Item>> FURNACE_ITEMS = new ArrayList<>(MAX_TIER);

    public static final RegistryObject<BlockEntityType<AcceleratedFurnaceBlockEntity>> FURNACE_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("accel_furnace", () -> new BlockEntityType<>(
                    (pos, state) -> new AcceleratedFurnaceBlockEntity(pos, state),
                    validBlocks()));

    static {
        for (int tier = 1; tier <= MAX_TIER; tier++) {
            final int furnaceTier = tier;
            final String name = "accel_furnace_" + tier;
            RegistryObject<AcceleratedFurnaceBlock> block = ModRegistry.block(name,
                    properties -> new AcceleratedFurnaceBlock(furnaceTier, properties),
                    blockProperties(name));
            RegistryObject<Item> item = ModRegistry.item(name,
                    properties -> new AcceleratedFurnaceItem(block.get(), furnaceTier, properties),
                    itemProperties(furnaceTier));
            FURNACES.add(block);
            FURNACE_ITEMS.add(item);
        }
    }

    private AcceleratedFurnaceBlocks() {
    }

    private static Set<Block> validBlocks() {
        Set<Block> blocks = new LinkedHashSet<>();
        for (RegistryObject<AcceleratedFurnaceBlock> furnace : FURNACES) {
            blocks.add(furnace.get());
        }
        return blocks;
    }

    private static BlockBehaviour.Properties blockProperties(String name) {
        return BlockBehaviour.Properties.of()
                .setId(ModRegistry.BLOCKS.key(name))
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

    /** 在模组构造器里调用。 */
    public static void register(BusGroup modBus) {
        BLOCK_ENTITY_TYPES.register(modBus);
    }
}
