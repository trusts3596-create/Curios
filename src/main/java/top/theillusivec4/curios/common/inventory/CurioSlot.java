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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.inventory.Slot;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.extensions.ICurioSlotExtension;
import top.theillusivec4.curios.api.type.ICurioSlot;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import top.theillusivec4.curios.mixin.core.AccessorEntity;

public class CurioSlot extends Slot implements ICurioSlot {

  private final String identifier;
  private final Player player;
  private final ICurioSlotExtension extension;
  private final IDynamicStackHandler handler;
  private final int handlerIndex;

  private final NonNullList<Boolean> renderStatuses;
  private final boolean canToggleRender;
  private List<Boolean> activeStatuses;
  private boolean isCosmetic;

  public CurioSlot(
      Player player,
      IDynamicStackHandler handler,
      Container container,
      int index,
      String identifier,
      int xPosition,
      int yPosition,
      NonNullList<Boolean> renders,
      List<Boolean> actives,
      boolean canToggleRender,
      boolean isCosmetic) {
    super(container, index, xPosition, yPosition);
    this.identifier = identifier;
    this.renderStatuses = renders;
    this.activeStatuses = actives;
    this.player = player;
    this.canToggleRender = canToggleRender;
    this.handler = handler;
    this.handlerIndex = index;
    this.extension = ICurioSlotExtension.from(identifier);
    this.isCosmetic = isCosmetic;
  }

  public IDynamicStackHandler getResourceHandler() {
    return this.handler;
  }

  public int getSlotIndex() {
    return this.handlerIndex;
  }

  @Deprecated(forRemoval = true)
  public String getIdentifier() {
    return this.identifier;
  }

  public boolean canToggleRender() {
    return this.canToggleRender;
  }

  public boolean isActiveState() {
    return this.activeStatuses.size() > this.handlerIndex && this.activeStatuses.get(
        this.handlerIndex);
  }

  public boolean isCosmetic() {
    return this.isCosmetic;
  }

  @Override
  public ICurioSlotExtension getSlotExtension() {
    return this.extension;
  }

  @Override
  public SlotContext getSlotContext() {
    return new SlotContext(identifier, player, this.handlerIndex, isCosmetic,
        isCosmetic || this.getRenderStatus());
  }

  public boolean getRenderStatus() {

    if (!this.canToggleRender) {
      return true;
    }
    return this.renderStatuses.size() > this.handlerIndex
        && this.renderStatuses.get(this.handlerIndex);
  }

  public List<Component> getSlotTooltip() {
    List<Component> tooltip = new ArrayList<>();
    tooltip.add(
        Component.translatableWithFallback("curios.identifier." + this.identifier,
            this.identifier.substring(0, 1).toUpperCase(Locale.ROOT)
                + this.identifier.substring(1).toLowerCase(Locale.ROOT)));

    if (this.isCosmetic) {
      tooltip.add(Component.translatable("curios.cosmetic").withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    if (!this.isActiveState()) {
      tooltip.add(Component.translatable("curios.tooltip.inactive").withStyle(ChatFormatting.RED));
    }
    tooltip = this.extension.getSlotTooltip(
        this.getSlotContext(),
        tooltip,
        TooltipFlag.Default.NORMAL);
    return tooltip;
  }

  public void setStackCopy(@NotNull ItemStack stack) {
    ItemStack current = this.getItem();
    boolean flag = current.isEmpty() && stack.isEmpty();
    this.set(stack);

    if (!flag
        && !ItemStack.matches(current, stack)
        && !((AccessorEntity) this.player).getFirstTick()
        && this.isActiveState()) {
      CuriosApi.getCurio(stack).ifPresent(curio -> curio.onEquipFromUse(this.getSlotContext()));
    }
  }

  @Override
  public boolean mayPlace(@NotNull ItemStack stack) {
    return this.handler.isValid(this.handlerIndex, stack);
  }

  @Override
  public boolean mayPickup(@NotNull Player player) {
    if (this.handler instanceof CuriosStacksResourceHandler resourceHandler) {
      return resourceHandler.canUnequip(this.handlerIndex);
    }
    return true;
  }

  @Override
  public boolean allowModification(@NotNull Player player) {
    return true;
  }

  @Override
  public int getMaxStackSize() {
    return 1;
  }

  @Override
  public Identifier getNoItemIcon() {
    ISlotType slotType = ISlotType.get(this.identifier);
    return slotType != null ? slotType.getIcon() : null;
  }

  @Override
  public String getId() {
    return this.identifier;
  }

  public static class CurioSlotContainer implements Container {

    private final IDynamicStackHandler handler;

    public CurioSlotContainer(IDynamicStackHandler handler) {
      this.handler = handler;
    }

    @Override
    public int getContainerSize() {
      return this.handler.getSlots();
    }

    @Override
    public boolean isEmpty() {
      for (int i = 0; i < this.handler.getSlots(); i++) {
        if (!this.handler.getStackInSlot(i).isEmpty()) {
          return false;
        }
      }
      return true;
    }

    @Override
    public ItemStack getItem(int slot) {
      return this.handler.getStackInSlot(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
      ItemStack existing = this.handler.getStackInSlot(slot);

      if (existing.isEmpty()) {
        return ItemStack.EMPTY;
      }
      int count = Math.min(amount, existing.getCount());
      ItemStack result = existing.copyWithCount(count);
      ItemStack remaining = existing.copy();
      remaining.shrink(count);
      this.handler.setStackInSlot(slot, remaining);
      return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
      ItemStack existing = this.handler.getStackInSlot(slot);
      this.handler.setStackInSlot(slot, ItemStack.EMPTY);
      return existing;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
      this.handler.setStackInSlot(slot, stack);
    }

    @Override
    public int getMaxStackSize() {
      return 1;
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player player) {
      return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
      return this.handler.isValid(slot, stack);
    }

    @Override
    public void clearContent() {
      for (int i = 0; i < this.handler.getSlots(); i++) {
        this.handler.setStackInSlot(i, ItemStack.EMPTY);
      }
    }
  }
}
