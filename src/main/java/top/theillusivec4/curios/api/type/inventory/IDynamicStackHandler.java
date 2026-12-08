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

package top.theillusivec4.curios.api.type.inventory;

import org.jetbrains.annotations.NotNull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public interface IDynamicStackHandler {

  void setStackInSlot(int slot, @NotNull ItemStack stack);

  @NotNull
  ItemStack getStackInSlot(int slot);

  void setPreviousStackInSlot(int slot, @NotNull ItemStack stack);

  ItemStack getPreviousStackInSlot(int slot);

  int getSlots();

  void grow(int amount);

  void shrink(int amount);

  boolean isValid(int slot, ItemStack stack);

  int getSlotLimit(int slot);

  void serialize(ValueOutput output);

  void deserialize(ValueInput input);
}
