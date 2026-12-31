package cn.safegriefing.mixin;

import cn.safegriefing.SafeGriefingRules;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 单次爆炸级别的保护。
 * <p>原版 {@code ServerExplosion.explode()} 的固定顺序是：
 * 计算范围 → {@code hurtEntities()}（对玩家/生物的伤害与击退）→ {@code interactWithBlocks()}（破坏方块）
 * → {@code createFire()}（点火）。</p>
 * <p>这里只拦「破坏方块」和「点火」两步，伤害与击退的方法完全不碰，所以爆炸本身照常发生。</p>
 * <p>判定依据是这次爆炸的直接来源实体，而不是任何共享的静态开关，因此多个爆炸同时发生也不会互相串扰。</p>
 */
@Mixin(ServerExplosion.class)
public abstract class ServerExplosionMixin {

	@Shadow
	@Final
	private ServerLevel level;

	@Shadow
	@Final
	private Entity source;

	@Inject(method = "interactWithBlocks(Ljava/util/List;)V", at = @At("HEAD"), cancellable = true)
	private void safegriefing$cancelBlockDestruction(List<BlockPos> positions, CallbackInfo ci) {
		if (SafeGriefingRules.protectsExplosion(this.level.getGameRules(), this.source)) {
			ci.cancel();
		}
	}

	@Inject(method = "createFire(Ljava/util/List;)V", at = @At("HEAD"), cancellable = true)
	private void safegriefing$cancelFire(List<BlockPos> positions, CallbackInfo ci) {
		// 只有来源受保护的那次爆炸才跳过点火；小型火球等其它点火机制不经过这里，不受影响。
		if (SafeGriefingRules.protectsExplosion(this.level.getGameRules(), this.source)) {
			ci.cancel();
		}
	}
}
