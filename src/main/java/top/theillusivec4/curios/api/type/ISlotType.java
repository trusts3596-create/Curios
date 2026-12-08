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

package top.theillusivec4.curios.api.type;

import com.mojang.serialization.Codec;
import java.util.Set;
import java.util.function.BiPredicate;
import org.jetbrains.annotations.Nullable;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosResources;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.internal.CuriosServices;

/**
 * This interface provides read-only data for slot types used throughout Curios.
 */
public interface ISlotType extends Comparable<ISlotType> {

  @Nullable
  static ISlotType get(String id) {
    return CuriosSlotTypes.getSlotTypes().get(id);
  }

  default String getId() {
    return this.getIdentifier();
  }

  Identifier getIcon();

  int getOrder();

  int getSize();

  boolean useNativeGui();

  boolean hasCosmetic();

  boolean canToggleRendering();

  DropRule getDropRule();

  Set<Identifier> getValidators();

  Set<EntityType<?>> getDefaultEntityTypes();

  default boolean isItemValid(SlotContext slotContext, ItemStack stack) {
    return CuriosSlotTypes.testPredicates(slotContext, stack, this.getValidators());
  }

  Identifier GENERIC_ICON = CuriosResources.resource("textures/gui/generic_icon.png");

  Codec<ISlotType> CODEC = CuriosServices.CODECS.slotTypeCodec();

  StreamCodec<RegistryFriendlyByteBuf, ISlotType> STREAM_CODEC =
      CuriosServices.CODECS.slotTypeStreamCodec();

  @Override
  default int compareTo(@NotNull ISlotType o) {

    if (this.getOrder() == o.getOrder()) {
      return this.getId().compareTo(o.getId());
    } else if (this.getOrder() > o.getOrder()) {
      return 1;
    } else {
      return -1;
    }
  }

  @Deprecated(since = "1.21.4")
  String getIdentifier();
}
