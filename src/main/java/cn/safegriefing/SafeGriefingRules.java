package cn.safegriefing;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * 五条独立规则：值为 true 表示「保护开启」（阻止该行为破坏方块），默认全部开启。
 * 规则以原版游戏规则形式注册，因此会出现在「编辑游戏规则」界面并随世界存档保存。
 */
public final class SafeGriefingRules {

	public static final String NAMESPACE = "safegriefing";

	/** 阻止末影人搬运方块（拾取与放置） */
	public static final GameRule<Boolean> ENDERMEN_MOVE_BLOCKS =
			register("endermen_move_blocks", true);

	/** 阻止苦力怕爆炸破坏方块（保留伤害与击退） */
	public static final GameRule<Boolean> CREEPER_EXPLOSIONS =
			register("creeper_explosions", true);

	/** 阻止凋零爆炸破坏方块（生成爆炸与凋零头颅爆炸，保留伤害与击退） */
	public static final GameRule<Boolean> WITHER_EXPLOSIONS =
			register("wither_explosions", true);

	/** 阻止凋零受伤时破坏周围方块 */
	public static final GameRule<Boolean> WITHER_DESTROYS_BLOCKS_WHEN_HURT =
			register("wither_destroys_blocks_when_hurt", true);

	/** 阻止生物发射的大型火球爆炸破坏方块（保留伤害与击退） */
	public static final GameRule<Boolean> FIREBALL_EXPLOSIONS =
			register("fireball_explosions", true);

	private SafeGriefingRules() {
	}

	private static GameRule<Boolean> register(String path, boolean defaultValue) {
		return GameRuleBuilder.forBoolean(defaultValue)
				.category(GameRuleCategory.MOBS)
				.buildAndRegister(Identifier.fromNamespaceAndPath(NAMESPACE, path));
	}

	/** 触发规则类加载，完成注册。必须在服务器 / 客户端世界加载之前调用。 */
	public static void init() {
		// 静态字段的初始化即注册过程，此处仅用于显式触发。
	}

	/** 末影人搬运方块是否受保护。 */
	public static boolean protectsEndermen(GameRules rules) {
		return Boolean.TRUE.equals(rules.get(ENDERMEN_MOVE_BLOCKS));
	}

	/** 凋零受伤破坏方块是否受保护。 */
	public static boolean protectsWitherHurt(GameRules rules) {
		return Boolean.TRUE.equals(rules.get(WITHER_DESTROYS_BLOCKS_WHEN_HURT));
	}

	/**
	 * 按爆炸的直接来源实体判定该次爆炸是否受保护。
	 * <p>只认下面这几类来源，其它任何爆炸（TNT、床、重生锚、风弹、末地水晶等）一律不受影响。</p>
	 */
	public static boolean protectsExplosion(GameRules rules, Entity source) {
		if (source == null) {
			return false;
		}
		if (source instanceof Creeper) {
			return Boolean.TRUE.equals(rules.get(CREEPER_EXPLOSIONS));
		}
		if (source instanceof LargeFireball) {
			return Boolean.TRUE.equals(rules.get(FIREBALL_EXPLOSIONS));
		}
		if (source instanceof WitherSkull) {
			return Boolean.TRUE.equals(rules.get(WITHER_EXPLOSIONS));
		}
		if (source instanceof WitherBoss) {
			return Boolean.TRUE.equals(rules.get(WITHER_EXPLOSIONS));
		}
		return false;
	}
}
