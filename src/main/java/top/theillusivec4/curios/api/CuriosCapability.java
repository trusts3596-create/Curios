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
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package top.theillusivec4.curios.api;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.CuriosConstants;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.common.capability.CurioInventory;
import top.theillusivec4.curios.common.capability.CurioInventoryCapability;

public class CuriosCapability {

  public static final Identifier ID_INVENTORY = CuriosResources.resource("inventory");
  public static final Identifier ID_ITEM_HANDLER = CuriosResources.resource("item_handler");
  public static final Identifier ID_ITEM = CuriosResources.resource("item");

  /**
   * The entity data attachment holding the raw curio inventory state. This is intentionally
   * non-persistent at the attachment layer; Curios persists it through the entity save mixin so
   * the same code path works for players, armor stands and other slot-capable entities.
   */
  public static final AttachmentType<CurioInventory> INVENTORY =
      AttachmentRegistry.create(ID_INVENTORY);

  public static ICuriosItemHandler getInventory(LivingEntity livingEntity) {
    boolean hasDefaultSlots =
        !CuriosSlotTypes.getDefaultEntitySlotTypes(livingEntity).isEmpty();

    if (!hasDefaultSlots && !livingEntity.hasAttached(INVENTORY)) {
      return null;
    }
    CurioInventory inventory = livingEntity.getAttachedOrCreate(INVENTORY,
                                                                () -> new CurioInventory(livingEntity));

    if (inventory.getOwner() != livingEntity) {
      CuriosConstants.LOG.info("Rebinding transferred curio inventory to new owner instance");
      inventory.setOwner(livingEntity);
    }

    if (!hasDefaultSlots) {
      return null;
    }

    if (inventory.asMap().isEmpty()) {
      inventory.resetInventory();
      inventory.markDataLoaded();
      inventory.clearConfigReload();
    } else if (inventory.needsConfigReload()) {
      inventory.loadInventoryConfiguration();
      inventory.clearConfigReload();
    }
    return new CurioInventoryCapability(livingEntity, inventory);
  }

  private CuriosCapability() {
  }
}
