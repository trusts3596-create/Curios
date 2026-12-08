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

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import top.theillusivec4.curios.api.common.DropRule;

public interface ICurioStacksHandler {

  IDynamicStackHandler getStacks();

  IDynamicStackHandler getCosmeticStacks();

  NonNullList<Boolean> getRenders();

  default NonNullList<Boolean> getActiveStates() {
    return NonNullList.create();
  }

  default void updateActiveState(int index) {

  }

  default boolean canToggleRendering() {
    return true;
  }

  default DropRule getDropRule() {
    return DropRule.DEFAULT;
  }

  int getSlots();

  int getBaseSize();

  boolean isVisible();

  boolean hasCosmetic();

  String getIdentifier();

  Map<Identifier, AttributeModifier> getModifiers();

  Set<AttributeModifier> getPermanentModifiers();

  Collection<AttributeModifier> getModifiersByOperation(AttributeModifier.Operation operation);

  void addTransientModifier(AttributeModifier modifier);

  void addPermanentModifier(AttributeModifier modifier);

  void removeModifier(Identifier id);

  void clearModifiers();

  void copyModifiers(ICurioStacksHandler other);

  void update();

  default CompoundTag getSyncTag() {
    return new CompoundTag();
  }

  default void applySyncTag(CompoundTag tag) {

  }

  void serialize(ValueOutput output);

  void deserialize(ValueInput input);
}
