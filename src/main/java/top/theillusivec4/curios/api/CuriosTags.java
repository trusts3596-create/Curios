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

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

/**
 * Collection of tags used by Curios.
 */
public final class CuriosTags {

  public static final TagKey<Item> BACK = createItemTag(CuriosSlotTypes.Preset.BACK);
  public static final TagKey<Item> BELT = createItemTag(CuriosSlotTypes.Preset.BELT);
  public static final TagKey<Item> BODY = createItemTag(CuriosSlotTypes.Preset.BODY);
  public static final TagKey<Item> BRACELET = createItemTag(CuriosSlotTypes.Preset.BRACELET);
  public static final TagKey<Item> CHARM = createItemTag(CuriosSlotTypes.Preset.CHARM);
  public static final TagKey<Item> CURIO = createItemTag(CuriosSlotTypes.Preset.CURIO);
  public static final TagKey<Item> FEET = createItemTag(CuriosSlotTypes.Preset.FEET);
  public static final TagKey<Item> HANDS = createItemTag(CuriosSlotTypes.Preset.HANDS);
  public static final TagKey<Item> HEAD = createItemTag(CuriosSlotTypes.Preset.HEAD);
  public static final TagKey<Item> NECKLACE = createItemTag(CuriosSlotTypes.Preset.NECKLACE);
  public static final TagKey<Item> RING = createItemTag(CuriosSlotTypes.Preset.RING);
  public static final TagKey<Item> GENERIC_EXCLUSIONS = createItemTag("generic_exclusions");
  public static final TagKey<EntityType<?>> PLAYER_LIKE = createEntityTypeTag("player_like");

  public static TagKey<EntityType<?>> createEntityTypeTag(String id) {
    return TagKey.create(Registries.ENTITY_TYPE, CuriosResources.resource(id));
  }

  public static TagKey<Item> createItemTag(CuriosSlotTypes.Preset preset) {
    return createItemTag(preset.id());
  }

  public static TagKey<Item> createItemTag(String id) {
    return TagKey.create(Registries.ITEM, CuriosResources.resource(id));
  }
}
