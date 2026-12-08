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

import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.common.capability.CurioInventory;

@Mixin(LivingEntity.class)
public class MixinLivingEntitySave {

  @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
  private void curios$save(ValueOutput output, CallbackInfo ci) {
    AttachmentTarget target = (AttachmentTarget) (Object) this;
    CurioInventory inventory = target.getAttached(CuriosCapability.INVENTORY);

    if (inventory != null && !inventory.asMap().isEmpty()) {
      inventory.serialize(output.child("CuriosInventory"));
    }
  }

  @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
  private void curios$read(ValueInput input, CallbackInfo ci) {
    AttachmentTarget target = (AttachmentTarget) (Object) this;
    CurioInventory inventory = target.getAttachedOrCreate(CuriosCapability.INVENTORY,
        () -> new CurioInventory((LivingEntity) (Object) this));

    if (input.child("CuriosInventory").isPresent()) {
      inventory.deserialize(input.childOrEmpty("CuriosInventory"));
    }
  }
}
