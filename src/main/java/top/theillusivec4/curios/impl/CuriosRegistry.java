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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package top.theillusivec4.curios.impl;

import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.CuriosResources;
import top.theillusivec4.curios.api.internal.services.ICuriosRegistry;
import top.theillusivec4.curios.common.inventory.container.CuriosMenu;
import top.theillusivec4.curios.server.command.CurioArgumentType;

public class CuriosRegistry implements ICuriosRegistry {

  public static DataComponentType<CurioAttributeModifiers> ATTRIBUTE_MODIFIERS;
  public static MenuType<CuriosMenu> CURIO_MENU;

  public static void init() {
    ArgumentTypeRegistry.registerArgumentType(CuriosResources.resource("slot_type"),
                                             CurioArgumentType.class,
                                             SingletonArgumentInfo.contextFree(
                                                 CurioArgumentType::slot));
    CURIO_MENU = Registry.register(BuiltInRegistries.MENU,
                                   CuriosResources.resource("curios_container"),
                                   new MenuType<>(CuriosMenu::new, FeatureFlags.VANILLA_SET));
    ATTRIBUTE_MODIFIERS = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
                                            CuriosResources.resource("attribute_modifiers"),
                                            DataComponentType.<CurioAttributeModifiers>builder()
                                                .persistent(CurioAttributeModifiers.CODEC)
                                                .networkSynchronized(
                                                    CurioAttributeModifiers.STREAM_CODEC)
                                                .cacheEncoding()
                                                .build());
  }

  @Override
  public DataComponentType<CurioAttributeModifiers> getAttributeModifierComponent() {
    return ATTRIBUTE_MODIFIERS;
  }
}
