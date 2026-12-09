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

package top.theillusivec4.curios.common.inventory;

import java.util.Objects;
import net.minecraft.core.NonNullList;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import top.theillusivec4.curios.api.event.CurioCanUnequipEvent;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

@NullMarked
public class CuriosStacksResourceHandler implements IDynamicStackHandler {

  protected final ISlotType slotType;
  @Nullable
  protected final LivingEntity livingEntity;
  protected NonNullList<ItemStack> stacks;
  protected NonNullList<Boolean> renderable;
  protected NonNullList<Boolean> active;
  protected NonNullList<ItemStack> previousStacks;
  protected NonNullList<Boolean> previousActive;
  protected final boolean isCosmetic;

  public CuriosStacksResourceHandler(ISlotType slotType, @Nullable LivingEntity livingEntity,
                                     boolean isCosmetic) {
    this.slotType = slotType;
    this.livingEntity = livingEntity;
    int size = slotType.getSize();
    this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
    this.previousStacks = NonNullList.withSize(size, ItemStack.EMPTY);
    this.renderable = NonNullList.withSize(size, true);
    this.active = NonNullList.withSize(size, true);
    this.previousActive = NonNullList.withSize(size, true);
    this.isCosmetic = isCosmetic;
  }

  public void setSize(int size) {
    size = Math.max(0, size);
    int currentSize = this.getSlots();

    if (currentSize != size) {
      NonNullList<ItemStack> resizedList = NonNullList.withSize(size, ItemStack.EMPTY);
      NonNullList<ItemStack> resizedPrevious = NonNullList.withSize(size, ItemStack.EMPTY);
      NonNullList<Boolean> resizedRenders = NonNullList.withSize(size, true);
      NonNullList<Boolean> resizedActives = NonNullList.withSize(size, true);
      NonNullList<Boolean> resizedPrevActives = NonNullList.withSize(size, true);

      for (int i = 0; i < size && i < currentSize; i++) {
        resizedList.set(i, this.stacks.get(i));
        resizedPrevious.set(i, this.previousStacks.get(i));
        resizedRenders.set(i, this.renderable.get(i));
        resizedActives.set(i, this.active.get(i));
        resizedPrevActives.set(i, this.previousActive.get(i));
      }
      this.stacks = resizedList;
      this.previousStacks = resizedPrevious;
      this.renderable = resizedRenders;
      this.active = resizedActives;
      this.previousActive = resizedPrevActives;
    }
  }

  public SlotContext getSlotContext(int index) {
    return new SlotContext(this.slotType.getId(), this.livingEntity, index, this.isCosmetic,
                           this.isRendering(index));
  }

  public boolean isRendering(int index) {
    Objects.checkIndex(index, this.getSlots());
    return this.renderable.get(index);
  }

  public NonNullList<Boolean> getRenders() {
    return this.renderable;
  }

  public boolean isActive(int index) {
    Objects.checkIndex(index, this.getSlots());
    return this.active.get(index);
  }

  public NonNullList<Boolean> getActiveStates() {
    return this.active;
  }

  public NonNullList<Boolean> getPreviousActive() {
    return this.previousActive;
  }

  @Override
  public boolean isValid(int index, ItemStack stack) {
    SlotContext ctx = this.getSlotContext(index);
    boolean originalResult = (CuriosApi.isStackValid(ctx, stack)
        && CuriosApi.getCurio(stack).map(curio -> curio.canEquip(ctx)).orElse(true));
    CurioCanEquipEvent equipEvent = new CurioCanEquipEvent(stack, ctx, originalResult);
    CurioCanEquipEvent.EVENT.invoker().onCanEquip(equipEvent);
    TriState result = equipEvent.getEquipResult();
    return (result == TriState.DEFAULT && originalResult) || result == TriState.TRUE;
  }

  @Override
  public int getSlotLimit(int slot) {
    return 1;
  }

  public boolean canUnequip(int index) {
    ItemStack existing = this.getStackInSlot(index);
    SlotContext ctx = this.getSlotContext(index);
    boolean isCreative = ctx.entity() instanceof Player player && player.isCreative();
    boolean originalResult = (existing.isEmpty()
        || isCreative
        || !EnchantmentHelper.has(existing, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE))
        && CuriosApi.getCurio(existing).map(curio -> curio.canUnequip(ctx)).orElse(true);
    CurioCanUnequipEvent unequipEvent = new CurioCanUnequipEvent(existing, ctx, originalResult);
    CurioCanUnequipEvent.EVENT.invoker().onCanUnequip(unequipEvent);
    TriState result = unequipEvent.getUnequipResult();
    return (result == TriState.DEFAULT && originalResult) || result == TriState.TRUE;
  }

  @Override
  public void setStackInSlot(int slot, ItemStack stack) {
    Objects.checkIndex(slot, this.getSlots());
    this.stacks.set(slot, stack);
  }

  @Override
  public ItemStack getStackInSlot(int slot) {
    Objects.checkIndex(slot, this.getSlots());
    return this.stacks.get(slot);
  }

  @Override
  public void setPreviousStackInSlot(int slot, ItemStack stack) {
    Objects.checkIndex(slot, this.getSlots());
    this.previousStacks.set(slot, stack);
  }

  @Override
  public ItemStack getPreviousStackInSlot(int slot) {
    Objects.checkIndex(slot, this.getSlots());
    return this.previousStacks.get(slot);
  }

  @Override
  public int getSlots() {
    return this.stacks.size();
  }

  @Override
  public void grow(int amount) {
    this.setSize(this.getSlots() + amount);
  }

  @Override
  public void shrink(int amount) {
    this.setSize(Math.max(0, this.getSlots() - amount));
  }

  @Override
  public void serialize(ValueOutput output) {
    ValueOutput.TypedOutputList<ItemStack> list =
        output.list("Items", ItemStack.OPTIONAL_CODEC);

    for (ItemStack stack : this.stacks) {
      list.add(stack);
    }
    output.store("Renders", com.mojang.serialization.Codec.BOOL.listOf(), this.renderable);
    output.store("ActiveStates", com.mojang.serialization.Codec.BOOL.listOf(), this.active);
  }

  @Override
  public void deserialize(ValueInput input) {
    int i = 0;

    for (ItemStack stack : input.listOrEmpty("Items", ItemStack.OPTIONAL_CODEC)) {

      if (i >= this.getSlots()) {
        break;
      }
      this.stacks.set(i, stack);
      i++;
    }

    if (i > 0 && i < this.getSlots()) {
      top.theillusivec4.curios.CuriosConstants.LOG.warn(
          "Curio slot data for '{}' contained {} entries for {} slots (legacy compacted save); "
              + "items are aligned from index 0 and may need manual rearrangement.",
          this.slotType.getId(), i, this.getSlots());
    }
    int j = 0;

    for (Boolean render : input.read("Renders", com.mojang.serialization.Codec.BOOL.listOf())
        .orElse(java.util.List.of())) {

      if (j >= this.renderable.size()) {
        break;
      }
      this.renderable.set(j, render);
      j++;
    }
    int k = 0;

    for (Boolean active : input.read("ActiveStates",
                                     com.mojang.serialization.Codec.BOOL.listOf())
        .orElse(java.util.List.of())) {

      if (k >= this.active.size()) {
        break;
      }
      this.active.set(k, active);
      k++;
    }
  }
}
