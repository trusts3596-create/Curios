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

package top.theillusivec4.curios.api.common;

import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import io.netty.buffer.ByteBuf;

public enum DropRule implements StringRepresentable {
  DEFAULT,
  ALWAYS_DROP,
  ALWAYS_KEEP,
  DESTROY;

  public static final StringRepresentable.EnumCodec<DropRule> CODEC =
      StringRepresentable.fromEnum(DropRule::values);
  public static final StreamCodec<ByteBuf, DropRule> STREAM_CODEC = ByteBufCodecs.idMapper(
      ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO), Enum::ordinal);

  @NotNull
  @Override
  public String getSerializedName() {
    return this.name().toLowerCase(Locale.ROOT);
  }
}
