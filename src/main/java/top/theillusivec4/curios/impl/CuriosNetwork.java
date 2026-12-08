package top.theillusivec4.curios.impl;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.internal.services.ICuriosNetwork;
import top.theillusivec4.curios.common.network.CuriosNetworking;
import top.theillusivec4.curios.common.network.server.SPacketBreak;

public class CuriosNetwork implements ICuriosNetwork {

  @Override
  public void breakCurioInSlot(SlotContext slotContext) {
    LivingEntity livingEntity = slotContext.entity();

    if (livingEntity != null && livingEntity.level() instanceof ServerLevel serverLevel) {
      SPacketBreak packet =
          new SPacketBreak(livingEntity.getId(), slotContext.identifier(), slotContext.index());
      CuriosNetworking.sendToTrackingAndSelf(livingEntity, packet);
    }
  }
}
