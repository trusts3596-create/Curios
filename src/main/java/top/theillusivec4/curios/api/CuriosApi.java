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

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.internal.CuriosServices;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.common.capability.ItemizedCurioCapability;

public final class CuriosApi {

  /**
   * Registers a {@link ICurioItem} instance to an item.
   */
  public static void registerCurio(Item item, ICurioItem curio) {
    CuriosServices.EXTENSIONS.registerCurioItem(curio, item);
  }

  /**
   * Gets a {@link Optional} of the curio capability attached to the {@link ItemStack}.
   */
  public static Optional<ICurio> getCurio(ItemStack stack) {
    return Optional.ofNullable(getCurioOrNull(stack));
  }

  /**
   * Gets the curio capability attached to the {@link ItemStack}, or null.
   */
  public static ICurio getCurioOrNull(ItemStack stack) {
    ICurioItem curioItem = CuriosServices.EXTENSIONS.getCurioItem(stack.getItem());

    if (curioItem == null && stack.getItem() instanceof ICurioItem itemCurio) {
      curioItem = itemCurio;
    }

    if (curioItem != null && curioItem.hasCurioCapability(stack)) {
      return new ItemizedCurioCapability(curioItem, stack);
    }
    return null;
  }

  /**
   * Gets a {@link Optional} of the curio inventory attached to the entity.
   */
  public static Optional<ICuriosItemHandler> getCuriosInventory(LivingEntity livingEntity) {

    if (livingEntity != null) {
      return Optional.ofNullable(getCuriosInventoryOrNull(livingEntity));
    } else {
      return Optional.empty();
    }
  }

  /**
   * Gets the curio inventory attached to the entity, or null.
   */
  public static ICuriosItemHandler getCuriosInventoryOrNull(LivingEntity livingEntity) {

    if (livingEntity == null) {
      return null;
    }
    return CuriosCapability.getInventory(livingEntity);
  }

  /**
   * Checks if the ItemStack is valid for a particular stack and slot context.
   */
  public static boolean isStackValid(SlotContext slotContext, ItemStack stack) {
    Map<String, ISlotType> results = new TreeMap<>();
    LivingEntity livingEntity = slotContext.entity();
    String id = slotContext.identifier();

    if (livingEntity != null) {
      results.putAll(CuriosSlotTypes.getItemSlotTypes(stack, livingEntity));
    } else {
      results.putAll(CuriosSlotTypes.getItemSlotTypes(stack, CuriosEnvironment.isClient()));
    }
    return results.containsKey(id);
  }

  /**
   * Gets a {@link Identifier} based on the provided {@link SlotContext}.
   */
  public static Identifier getSlotId(SlotContext slotContext) {
    return CuriosResources.resource(slotContext.identifier() + slotContext.index());
  }

  /**
   * Performs breaking behavior used in the runnable through
   * {@link ItemStack#hurtAndBreak(int, ServerLevel, LivingEntity, Consumer)}.
   */
  public static void broadcastCurioBreakEvent(SlotContext slotContext) {
    CuriosServices.NETWORK.breakCurioInSlot(slotContext);
  }
}
