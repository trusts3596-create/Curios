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

package top.theillusivec4.curios;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.extensions.RegisterCuriosExtensionsEvent;
import top.theillusivec4.curios.common.CuriosCommonEvents;
import top.theillusivec4.curios.common.data.CuriosSlotResources;
import top.theillusivec4.curios.common.network.CuriosNetworking;
import top.theillusivec4.curios.config.CuriosConfig;
import top.theillusivec4.curios.impl.CuriosRegistry;
import top.theillusivec4.curios.server.command.CuriosCommand;

public class CuriosFabric implements ModInitializer {

  public static String itemCacheKey(ItemStack stack) {
    return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString() +
        (!stack.getComponents().isEmpty() ?
         stack.getComponents().stream().map(TypedDataComponent::toString)
             .reduce((s, s2) -> s + s2) : "");
  }

  @Override
  public void onInitialize() {
    CuriosConfig.load();
    // force the attachment type to be registered before any entity is created
    CuriosCapability.INVENTORY.getClass();
    CuriosRegistry.init();
    CuriosNetworking.register();
    CuriosCommonEvents.register();
    ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(
        CuriosSlotResources.SERVER);
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> CuriosCommand.register(dispatcher,
                                                                            registryAccess));
    RegisterCuriosExtensionsEvent.EVENT.invoker()
        .registerExtensions(new RegisterCuriosExtensionsEvent());
    CuriosConstants.LOG.info("Curios API (Fabric) initialized");

    // Force mixin target classes to load early so injections are validated at startup.
    for (String className : new String[]{
        "net.minecraft.world.entity.player.Player",
        "net.minecraft.world.entity.LivingEntity",
        "net.minecraft.world.entity.player.Inventory",
        "net.minecraft.world.level.block.PowderSnowBlock",
        "net.minecraft.world.entity.monster.piglin.PiglinAi",
        "net.minecraft.world.inventory.AbstractContainerMenu"
    }) {
      try {
        Class.forName(className, false, CuriosFabric.class.getClassLoader());
      } catch (ClassNotFoundException e) {
        CuriosConstants.LOG.warn("Failed to preload {}", className, e);
      }
    }
  }
}
