package cn.safegriefing.mixin;

import cn.safegriefing.SafeGriefingRules;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 末影人「拾取方块」与「放置方块」两个 AI 目标。
 * <p>两个目标的 {@code canUse()} 都以 {@code MOB_GRIEFING} 作为闸门；这里只把这个闸门的读取结果改成 false，
 * 目标自身的其它判断逻辑保持原样。目标不启动，末影人就不会拾取、也不会放置方块，
 * 而瞬移、攻击、受惊等其它行为完全不受影响。</p>
 */
@Mixin(targets = {
		"net.minecraft.world.entity.monster.Enderman$EndermanTakeBlockGoal",
		"net.minecraft.world.entity.monster.Enderman$EndermanLeaveBlockGoal"
})
public abstract class EndermanGoalsMixin {

	@Redirect(
			method = "canUse()Z",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"
			)
	)
	private Object safegriefing$endermenGate(GameRules rules, GameRule<?> rule) {
		Object vanillaValue = rules.get(rule);
		boolean gate = rule == GameRules.MOB_GRIEFING && SafeGriefingRules.protectsEndermen(rules);
		if (gate) {
			return Boolean.FALSE;
		}
		return vanillaValue;
	}
}
