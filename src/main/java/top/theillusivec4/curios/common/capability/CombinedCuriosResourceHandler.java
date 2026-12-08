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

package top.theillusivec4.curios.common.capability;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.common.inventory.CuriosResourceHandler;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public class CombinedCuriosResourceHandler implements Storage<ItemVariant> {

  private final Storage<ItemVariant>[] handlers;

  @SafeVarargs
  public CombinedCuriosResourceHandler(Storage<ItemVariant>... handlers) {
    this.handlers = handlers;
  }

  public static Storage<ItemVariant> from(LivingEntity entity) {
    ICuriosItemHandler handler = CuriosApi.getCuriosInventoryOrNull(entity);

    if (handler == null) {
      return new CombinedCuriosResourceHandler();
    }
    List<Storage<ItemVariant>> list = new ArrayList<>();

    for (ICurioStacksHandler stacksHandler : handler.getCurios().values()) {
      list.add(new CuriosResourceHandler(stacksHandler.getStacks()));
    }
    return new CombinedCuriosResourceHandler(list.toArray(Storage[]::new));
  }

  @Override
  public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
    long inserted = 0;

    for (Storage<ItemVariant> handler : this.handlers) {
      inserted += handler.insert(resource, maxAmount - inserted, transaction);

      if (inserted >= maxAmount) {
        break;
      }
    }
    return inserted;
  }

  @Override
  public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
    long extracted = 0;

    for (Storage<ItemVariant> handler : this.handlers) {
      extracted += handler.extract(resource, maxAmount - extracted, transaction);

      if (extracted >= maxAmount) {
        break;
      }
    }
    return extracted;
  }

  @Override
  public Iterator<StorageView<ItemVariant>> iterator() {
    List<StorageView<ItemVariant>> views = new ArrayList<>();

    for (Storage<ItemVariant> handler : this.handlers) {
      handler.iterator().forEachRemaining(views::add);
    }
    return views.iterator();
  }
}
