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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import top.theillusivec4.curios.api.SlotContext;

public abstract class CurioChangeEvent {

  public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
      listeners -> event -> {
        for (Listener listener : listeners) {
          listener.onChange(event);
        }
      });

  public interface Listener {
    void onChange(CurioChangeEvent event);
  }

  private final LivingEntity livingEntity;
  private final SlotContext slotContext;
  private final ItemStack from;
  private final ItemStack to;

  @ApiStatus.Internal
  public CurioChangeEvent(LivingEntity livingEntity, @NotNull SlotContext slotContext,
                          @NotNull ItemStack from, @NotNull ItemStack to) {
    this.livingEntity = livingEntity;
    this.slotContext = slotContext;
    this.from = from;
    this.to = to;
  }

  public LivingEntity getEntity() {
    return this.livingEntity;
  }

  public SlotContext getSlotContext() {
    return this.slotContext;
  }

  @NotNull
  public ItemStack getFrom() {
    return this.from;
  }

  @NotNull
  public ItemStack getTo() {
    return this.to;
  }

  public static class Item extends CurioChangeEvent {

    public Item(LivingEntity livingEntity, @NotNull SlotContext slotContext,
                @NotNull ItemStack from, @NotNull ItemStack to) {
      super(livingEntity, slotContext, from, to);
    }
  }

  public static class State extends CurioChangeEvent {

    public State(LivingEntity livingEntity, @NotNull SlotContext slotContext,
                 @NotNull ItemStack from, @NotNull ItemStack to) {
      super(livingEntity, slotContext, from, to);
    }
  }
}
