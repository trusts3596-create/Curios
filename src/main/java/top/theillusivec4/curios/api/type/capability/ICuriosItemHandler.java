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

package top.theillusivec4.curios.api.type.capability;

import com.google.common.collect.Multimap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public interface ICuriosItemHandler {

  Map<String, ICurioStacksHandler> getCurios();

  void setCurios(Map<String, ICurioStacksHandler> map);

  int getSlots();

  default int getVisibleSlots() {
    return this.getSlots();
  }

  void reset();

  Optional<ICurioStacksHandler> getStacksHandler(String identifier);

  /**
   * Gets a transfer view of all equipped curio stacks (excluding cosmetics).
   */
  Storage<ItemVariant> getEquippedCurios();

  void setEquippedCurio(String identifier, int index, ItemStack stack);

  default boolean isEquipped(Item item) {
    return this.findFirstCurio(item).isPresent();
  }

  default boolean isEquipped(Predicate<ItemStack> filter) {
    return this.findFirstCurio(filter).isPresent();
  }

  default boolean isSlotActive(String identifier, int index) {
    return this.getStacksHandler(identifier).map(stackHandler -> {
      NonNullList<Boolean> activeStates = stackHandler.getActiveStates();

      if (index < activeStates.size()) {
        return activeStates.get(index);
      }
      return true;
    }).orElse(true);
  }

  default void setSlotActive(String identifier, int index, boolean active) {
    this.getStacksHandler(identifier).ifPresent(stackHandler -> {
      NonNullList<Boolean> activeStates = stackHandler.getActiveStates();

      if (index < activeStates.size()) {
        activeStates.set(index, active);
      }
    });
  }

  default void setSlotsActive(String identifier, boolean active) {
    this.getStacksHandler(identifier).ifPresent(stackHandler -> {
      NonNullList<Boolean> activeStates = stackHandler.getActiveStates();
      activeStates.replaceAll(ignored -> active);
    });
  }

  Optional<SlotResult> findFirstCurio(Item item);

  Optional<SlotResult> findFirstCurio(Predicate<ItemStack> filter);

  Optional<SlotResult> findFirstCurio(Predicate<ItemStack> filter, String cacheKey);

  default Optional<SlotResult> findFirstCurio(Predicate<ItemStack> filter, boolean includeInactive,
                                              String cacheKey) {
    return this.findFirstCurio(filter, cacheKey);
  }

  List<SlotResult> findCurios(Item item);

  List<SlotResult> findCurios(Predicate<ItemStack> filter);

  default List<SlotResult> findCurios(Predicate<ItemStack> filter, boolean includeInactive,
                                      String cacheKey) {
    return this.findCurios(filter);
  }

  List<SlotResult> findCurios(String... identifiers);

  default List<SlotResult> findCurios(boolean includeInactive, String... identifiers) {
    return this.findCurios(identifiers);
  }

  Optional<SlotResult> findCurio(String identifier, int index);

  default Optional<SlotResult> findCurio(String identifier, int index, boolean includeInactive) {
    return this.findCurio(identifier, index);
  }

  LivingEntity getWearer();

  void loseInvalidStack(ItemStack stack);

  void handleInvalidStacks();

  int getFortuneLevel(@Nullable LootContext lootContext);

  int getLootingLevel(@Nullable LootContext lootContext);

  ListTag saveInventory(boolean clear);

  void loadInventory(ListTag data);

  Set<ICurioStacksHandler> getUpdatingInventories();

  default void addTransientSlotModifier(String slot, Identifier id, double amount,
                                        AttributeModifier.Operation operation) {

  }

  void addTransientSlotModifiers(Multimap<String, AttributeModifier> modifiers);

  default void addPermanentSlotModifier(String slot, Identifier id, double amount,
                                        AttributeModifier.Operation operation) {

  }

  void addPermanentSlotModifiers(Multimap<String, AttributeModifier> modifiers);

  default void removeSlotModifier(String slot, Identifier id) {

  }

  void removeSlotModifiers(Multimap<String, AttributeModifier> modifiers);

  void clearSlotModifiers();

  Multimap<String, AttributeModifier> getModifiers();

  void loadDatapacks();

  void clearCachedSlotModifiers();

  void serialize(ValueOutput output);

  void deserialize(ValueInput input);
}
