package top.lenmei233.acceleratedfurnace;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 第 N 阶加速熔炉：原版熔炉的全部功能 + 每阶 +20% 熔炼速度。
 * 十阶是十个独立方块，两个同阶熔炉可以合成高一阶（配方见 data/.../recipe）。
 */
public class AcceleratedFurnaceBlock extends AbstractFurnaceBlock {
    /** 每阶额外提升的熔炼速度（20%）。 */
    public static final float SPEED_PER_TIER = 0.2F;

    /** NeoForge 1.21.1 起方块必须提供 codec；数据驱动定义时可用 "tier" 字段。 */
    private static final MapCodec<AcceleratedFurnaceBlock> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.intRange(1, AcceleratedFurnaceBlocks.MAX_TIER).fieldOf("tier")
                            .forGetter(AcceleratedFurnaceBlock::getTier),
                    propertiesCodec())
                    .apply(instance, AcceleratedFurnaceBlock::new));

    private final int tier;

    public AcceleratedFurnaceBlock(int tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    /** 1 到 10。 */
    public int getTier() {
        return tier;
    }

    /** 相对原版熔炉的烧炼速度倍率：第 1 阶 1.2 倍，第 10 阶 3.0 倍。 */
    public float getSpeedFactor() {
        return 1.0F + SPEED_PER_TIER * tier;
    }

    /** 界面上展示的加速百分比（20 到 200）。 */
    public int getSpeedPercent() {
        return Math.round(SPEED_PER_TIER * tier * 100.0F);
    }

    @Override
    protected MapCodec<? extends AcceleratedFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AcceleratedFurnaceBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (blockEntity instanceof AcceleratedFurnaceBlockEntity furnace && tickLevel instanceof ServerLevel serverLevel) {
                AcceleratedFurnaceBlockEntity.serverTick(serverLevel, tickPos, tickState, furnace);
            }
        };
    }

    @Override
    protected void openContainer(Level level, BlockPos pos, Player player) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof AcceleratedFurnaceBlockEntity) {
            player.openMenu((AcceleratedFurnaceBlockEntity) blockEntity);
        }
    }

    /** 燃烧时的粒子与音效反馈：层数越高火星越多、声音越沉越响，满阶喷火柱。 */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }

        double centerX = pos.getX() + 0.5D;
        double centerY = pos.getY();
        double centerZ = pos.getZ() + 0.5D;

        // 炉口（正面）位置，参考原版熔炉取“炉口正前方偏下”的随机点
        Direction facing = state.getValue(FACING);
        Direction.Axis axis = facing.getAxis();
        double sideSpread = random.nextDouble() * 0.6D - 0.3D;
        double offsetX = axis == Direction.Axis.X ? facing.getStepX() * 0.52D : sideSpread;
        double offsetZ = axis == Direction.Axis.Z ? facing.getStepZ() * 0.52D : sideSpread;
        double offsetY = random.nextDouble() * 6.0D / 16.0D;

        double mouthX = centerX + offsetX;
        double mouthY = centerY + offsetY;
        double mouthZ = centerZ + offsetZ;

        // 每层多一簇火星
        int sparks = 1 + tier * 2 / 5;
        for (int i = 0; i < sparks; i++) {
            level.addParticle(ParticleTypes.FLAME,
                    mouthX + jitter(random, 0.18D), mouthY + jitter(random, 0.08D), mouthZ + jitter(random, 0.18D),
                    jitter(random, 0.01D), 0.02D + random.nextDouble() * 0.02D, jitter(random, 0.01D));
        }

        // 高阶：溅出的金属火星
        if (tier >= 4 && random.nextFloat() < 0.15F + tier * 0.03F) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    mouthX + jitter(random, 0.16D), mouthY + jitter(random, 0.08D), mouthZ + jitter(random, 0.16D),
                    jitter(random, 0.04D), 0.02D + random.nextDouble() * 0.04D, jitter(random, 0.04D));
        }

        // 少量烟
        if (random.nextFloat() < 0.35F) {
            level.addParticle(ParticleTypes.SMOKE,
                    mouthX + jitter(random, 0.2D), mouthY + 0.55D, mouthZ + jitter(random, 0.2D),
                    0.0D, 0.01D, 0.0D);
        }

        // 满阶：炉顶喷出火柱
        if (tier >= AcceleratedFurnaceBlocks.MAX_TIER) {
            for (int i = 0; i < 2; i++) {
                level.addParticle(ParticleTypes.FLAME,
                        centerX + jitter(random, 0.28D), centerY + 1.0D + random.nextDouble() * 0.5D,
                        centerZ + jitter(random, 0.28D),
                        0.0D, 0.04D + random.nextDouble() * 0.03D, 0.0D);
            }
            if (random.nextFloat() < 0.25F) {
                level.addParticle(ParticleTypes.LAVA,
                        centerX + jitter(random, 0.22D), centerY + 1.35D, centerZ + jitter(random, 0.22D),
                        0.0D, 0.0D, 0.0D);
            }
        }

        // 燃烧音效：层数越高越响、越低沉
        if (random.nextDouble() < 0.1D + tier * 0.012D) {
            SoundEvent crackle = tier >= 8 ? SoundEvents.BLASTFURNACE_FIRE_CRACKLE : SoundEvents.FURNACE_FIRE_CRACKLE;
            float volume = 0.16F + tier * 0.03F;
            float pitch = 1.05F - tier * 0.02F + random.nextFloat() * 0.08F;
            level.playLocalSound(centerX, centerY, centerZ, crackle, SoundSource.BLOCKS, volume, pitch, false);
        }
    }

    private static double jitter(RandomSource random, double amount) {
        return (random.nextDouble() - 0.5D) * 2.0D * amount;
    }
}
