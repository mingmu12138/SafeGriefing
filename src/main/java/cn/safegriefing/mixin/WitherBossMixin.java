package cn.safegriefing.mixin;

import cn.safegriefing.SafeGriefingRules;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 凋零「受伤时破坏周围方块」。
 * <p>这条路径不走爆炸对象：原版在 {@code customServerAiStep} 里用 {@code MOB_GRIEFING}
 * 决定是否执行一圈逐方块的 {@code destroyBlock}。这里只把这一次读取的结果改成 false，
 * 凋零照常受伤、照常战斗、照常发射凋零头颅。</p>
 * <p>凋零的血量、仇恨、攻击逻辑一律不碰。</p>
 */
@Mixin(WitherBoss.class)
public abstract class WitherBossMixin {

	@Redirect(
			method = "customServerAiStep(Lnet/minecraft/server/level/ServerLevel;)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"
			)
	)
	private Object safegriefing$witherHurtGate(GameRules rules, GameRule<?> rule) {
		Object vanillaValue = rules.get(rule);
		if (rule == GameRules.MOB_GRIEFING && SafeGriefingRules.protectsWitherHurt(rules)) {
			return Boolean.FALSE;
		}
		return vanillaValue;
	}
}
