/*
 * Copyright (c) 2018-2024 C4
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Curios is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package top.theillusivec4.curios.mixin.core;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.common.CuriosCommonEvents;
import top.theillusivec4.curios.mixin.CuriosCommonMixinHooks;

@Mixin(LivingEntity.class)
public class MixinLivingEntity {

  @SuppressWarnings("ConstantConditions")
  @Inject(at = @At("TAIL"), method = "canFreeze()Z", cancellable = true)
  public void curio$canFreeze(CallbackInfoReturnable<Boolean> cir) {

    if (CuriosCommonMixinHooks.isFreezeImmune((LivingEntity) (Object) this)) {
      cir.setReturnValue(false);
    }
  }

  @Inject(method = "setItemSlot", at = @At("HEAD"))
  private void curios$beforeSetItemSlot(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
    this.curios$equipmentBefore = ((LivingEntity) (Object) this).getItemBySlot(slot).copy();
  }

  @Inject(method = "setItemSlot", at = @At("TAIL"))
  private void curios$afterSetItemSlot(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
    ItemStack before = this.curios$equipmentBefore;

    if (before != null && !ItemStack.matches(before, stack)) {
      CuriosCommonEvents.equipmentChanged((LivingEntity) (Object) this, slot, before, stack);
    }
  }

  @Unique
  private ItemStack curios$equipmentBefore = null;
}
