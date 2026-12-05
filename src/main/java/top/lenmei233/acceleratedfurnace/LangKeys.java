package top.lenmei233.acceleratedfurnace;

/**
 * 模组里所有玩家可见文本的翻译键（i18n）。
 *
 * <p>任何新文本都先在这里加一个键，再到 {@code assets/accelerated_furnace/lang/*.json}
 * 里补齐所有语言，避免 Java 里散落字符串。方块名沿用注册名自动生成的
 * {@code block.accelerated_furnace.accel_furnace_N}，不需要单独列在这里。</p>
 *
 * <p>占位符统一用带序号的形式（{@code %1$s}、{@code %2$s}），这样译文可以自由调整语序；
 * 字面百分号写成 {@code %%}。</p>
 *
 * <p>成就的标题与说明由 {@code data/accelerated_furnace/advancements/*.json} 直接引用，
 * 键固定为 {@code advancements.accelerated_furnace.<成就名>.title} 与
 * {@code advancements.accelerated_furnace.<成就名>.description}，同样要在所有语言里补齐。</p>
 */
public final class LangKeys {
    private static final String TOOLTIP_PREFIX = "tooltip.accelerated_furnace.";

    /** 烧炼速度加成，参数：百分比数值。 */
    public static final String TOOLTIP_SPEED = TOOLTIP_PREFIX + "speed";
    /** 当前阶数 / 最高阶数，参数：当前阶、最高阶。 */
    public static final String TOOLTIP_STACK = TOOLTIP_PREFIX + "stack";
    /** 两个同阶可以合成高一阶。 */
    public static final String TOOLTIP_COMBINE = TOOLTIP_PREFIX + "combine";
    /** 已经是满阶时的说明。 */
    public static final String TOOLTIP_MAX = TOOLTIP_PREFIX + "max";
    /** 资源包（模组资源）描述。 */
    public static final String PACK_DESCRIPTION = "pack.accelerated_furnace.description";

    private LangKeys() {
    }

    /** 第 {@code tier} 阶方块的名称翻译键，例如 {@code block.accelerated_furnace.accel_furnace_3}。 */
    public static String blockName(int tier) {
        return "block." + GeneratedMod.MOD_ID + ".accel_furnace_" + tier;
    }
}
