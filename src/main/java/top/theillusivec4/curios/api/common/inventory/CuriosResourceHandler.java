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

package top.theillusivec4.curios.api.common.inventory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * A Fabric transfer {@link Storage} view over a curio stack handler. Provided as the closest
 * Fabric equivalent of NeoForge's item {@code ResourceHandler} that upstream exposes.
 */
public class CuriosResourceHandler implements Storage<ItemVariant> {

  private final IDynamicStackHandler curioStacks;

  public CuriosResourceHandler(IDynamicStackHandler curioStacks) {
    this.curioStacks = curioStacks;
  }

  public IDynamicStackHandler getHandler() {
    return this.curioStacks;
  }

  @Override
  public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
    long inserted = 0;

    for (int i = 0; i < this.curioStacks.getSlots() && inserted < maxAmount; i++) {
      ItemStack existing = this.curioStacks.getStackInSlot(i);
      int limit = this.curioStacks.getSlotLimit(i);

      if (existing.isEmpty()) {

        if (this.curioStacks.isValid(i, resource.toStack((int) Math.min(maxAmount - inserted,
                                                                        resource.toStack().getMaxStackSize())))) {
          int amount = (int) Math.min(maxAmount - inserted, Math.min(limit,
                                                                     resource.toStack().getMaxStackSize()));
          this.curioStacks.setStackInSlot(i, resource.toStack(amount));
          inserted += amount;
        }
      } else if (ItemVariant.of(existing).equals(resource)) {
        int space = Math.min(limit, resource.toStack().getMaxStackSize()) - existing.getCount();

        if (space > 0) {
          int amount = (int) Math.min(maxAmount - inserted, space);
          ItemStack copy = existing.copy();
          copy.setCount(copy.getCount() + amount);
          this.curioStacks.setStackInSlot(i, copy);
          inserted += amount;
        }
      }
    }
    return inserted;
  }

  @Override
  public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
    long extracted = 0;

    for (int i = 0; i < this.curioStacks.getSlots() && extracted < maxAmount; i++) {
      ItemStack existing = this.curioStacks.getStackInSlot(i);

      if (!existing.isEmpty() && ItemVariant.of(existing).equals(resource)) {
        int amount = (int) Math.min(maxAmount - extracted, existing.getCount());

        if (amount > 0) {
          ItemStack copy = existing.copy();
          copy.shrink(amount);
          this.curioStacks.setStackInSlot(i, copy);
          extracted += amount;
        }
      }
    }
    return extracted;
  }

  @Override
  public Iterator<StorageView<ItemVariant>> iterator() {
    List<StorageView<ItemVariant>> views = new ArrayList<>();

    for (int i = 0; i < this.curioStacks.getSlots(); i++) {
      views.add(new SlotView(this.curioStacks, i));
    }
    return views.iterator();
  }

  private record SlotView(IDynamicStackHandler handler, int index) implements StorageView<ItemVariant> {

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
      ItemStack existing = this.handler.getStackInSlot(this.index);

      if (!existing.isEmpty() && ItemVariant.of(existing).equals(resource)) {
        int amount = (int) Math.min(maxAmount, existing.getCount());
        ItemStack copy = existing.copy();
        copy.shrink(amount);
        this.handler.setStackInSlot(this.index, copy);
        return amount;
      }
      return 0;
    }

    @Override
    public boolean isResourceBlank() {
      return this.handler.getStackInSlot(this.index).isEmpty();
    }

    @Override
    public ItemVariant getResource() {
      return ItemVariant.of(this.handler.getStackInSlot(this.index));
    }

    @Override
    public long getAmount() {
      return this.handler.getStackInSlot(this.index).getCount();
    }

    @Override
    public long getCapacity() {
      return this.handler.getSlotLimit(this.index);
    }
  }
}
