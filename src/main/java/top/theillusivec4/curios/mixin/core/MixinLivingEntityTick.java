package top.theillusivec4.curios.mixin.core;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.common.CuriosCommonEvents;

@Mixin(LivingEntity.class)
public class MixinLivingEntityTick {

  @Inject(method = "tick", at = @At("TAIL"))
  private void curios$tick(CallbackInfo ci) {
    CuriosCommonEvents.tickEntity((LivingEntity) (Object) this);
  }
}
