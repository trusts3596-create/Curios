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

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

public class DropRulesEvent {

  public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
      listeners -> event -> {
        for (Listener listener : listeners) {
          listener.gatherDropRules(event);
        }
      });

  public interface Listener {
    void gatherDropRules(DropRulesEvent event);
  }

  private final LivingEntity entity;
  private final DamageSource source;
  private final int lootingLevel;
  private final boolean recentlyHit;
  private final ICuriosItemHandler curioHandler;
  private final List<Pair<Predicate<ItemStack>, DropRule>> overrides = new ArrayList<>();

  public DropRulesEvent(LivingEntity entity, ICuriosItemHandler handler, DamageSource source,
                        int lootingLevel, boolean recentlyHit) {
    this.entity = entity;
    this.source = source;
    this.lootingLevel = lootingLevel;
    this.recentlyHit = recentlyHit;
    this.curioHandler = handler;
  }

  public LivingEntity getEntity() {
    return this.entity;
  }

  public DamageSource getSource() {
    return this.source;
  }

  public int getLootingLevel() {
    return this.lootingLevel;
  }

  public boolean isRecentlyHit() {
    return this.recentlyHit;
  }

  public ICuriosItemHandler getCurioHandler() {
    return this.curioHandler;
  }

  public void addOverride(Predicate<ItemStack> predicate, DropRule dropRule) {
    this.overrides.add(new Pair<>(predicate, dropRule));
  }

  public ImmutableList<Pair<Predicate<ItemStack>, DropRule>> getOverrides() {
    return ImmutableList.copyOf(this.overrides);
  }
}
