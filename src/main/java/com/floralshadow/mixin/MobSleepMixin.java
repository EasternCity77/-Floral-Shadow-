package com.floralshadow.mixin;

import com.floralshadow.registry.ModMobEffects;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 催眠状态 AI 冻结 Mixin：当生物处于「催眠」状态时暂停其大脑与寻路决策，
 * 效果结束或被牛奶解除后立即自然苏醒，绝不残留锁死状态。
 */
@Mixin(Mob.class)
public abstract class MobSleepMixin {
	@Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
	private void floralShadow$freezeSleepingMobAi(CallbackInfo ci) {
		Mob self = (Mob) (Object) this;
		if (self.hasEffect(ModMobEffects.SLEEP)) {
			self.getNavigation().stop();
			self.setTarget(null);
			ci.cancel();
		}
	}
}
