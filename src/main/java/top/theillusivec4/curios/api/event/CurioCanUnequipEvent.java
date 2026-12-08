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

package top.theillusivec4.curios.api.event;

import org.jetbrains.annotations.NotNull;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.util.TriState;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import top.theillusivec4.curios.api.SlotContext;

public class CurioCanUnequipEvent {

  public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
      listeners -> event -> {
        for (Listener listener : listeners) {
          listener.onCanUnequip(event);
        }
      });

  public interface Listener {
    void onCanUnequip(CurioCanUnequipEvent event);
  }

  private final SlotContext slotContext;
  private final ItemStack stack;
  private final boolean originalResult;
  private TriState result;

  @ApiStatus.Internal
  public CurioCanUnequipEvent(ItemStack stack, @NotNull SlotContext slotContext,
                              boolean originalResult) {
    this.slotContext = slotContext;
    this.stack = stack;
    this.originalResult = originalResult;
    this.result = TriState.DEFAULT;
  }

  public boolean getOriginalUnequipResult() {
    return this.originalResult;
  }

  public TriState getUnequipResult() {
    return this.result;
  }

  public void setUnequipResult(boolean result) {
    this.result = result ? TriState.TRUE : TriState.FALSE;
  }

  public void setUnequipResult(TriState result) {
    this.result = result;
  }

  public SlotContext getSlotContext() {
    return this.slotContext;
  }

  public ItemStack getStack() {
    return this.stack;
  }
}
