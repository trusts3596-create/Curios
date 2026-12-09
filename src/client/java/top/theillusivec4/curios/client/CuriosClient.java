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

package top.theillusivec4.curios.client;

import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import top.theillusivec4.curios.api.CuriosResources;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.client.screen.CuriosScreen;
import top.theillusivec4.curios.client.screen.CuriosScreenEvents;
import top.theillusivec4.curios.common.network.client.CPacketRequestSync;
import top.theillusivec4.curios.common.network.client.CuriosClientPayloadHandler;
import top.theillusivec4.curios.config.CuriosClientConfig;
import top.theillusivec4.curios.impl.CuriosClientExtensions;
import top.theillusivec4.curios.impl.CuriosRegistry;

public class CuriosClient implements ClientModInitializer {

  public static final RenderStateDataKey<List<SlotResult>> CUSTOM_RENDER =
      RenderStateDataKey.create(() -> CuriosResources.resource("custom_render").toString());

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static void registerLayer(LivingEntityRenderer<?, ?, ?> renderer,
                                    LivingEntityRenderLayerRegistrationCallback.RegistrationHelper helper,
                                    net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
    helper.register(new CuriosLayer(renderer, context));
  }

  @Override
  public void onInitializeClient() {
    CuriosClientConfig.load();
    KeyMappingHelper.registerKeyMapping(CuriosKeyMappings.OPEN_CURIOS_INVENTORY);
    CuriosClientPayloadHandler.register();
    ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                                                 ClientPlayNetworking.send(
                                                     new CPacketRequestSync()));
    CuriosClientEvents.register();
    CuriosScreenEvents.register();
    MenuScreens.register(CuriosRegistry.CURIO_MENU, CuriosScreen::new);
    LivingEntityRenderLayerRegistrationCallback.EVENT.register(
        (entityType, renderer, helper, context) -> registerLayer(renderer, helper, context));
    ClientLifecycleEvents.CLIENT_STARTED.register(client ->
                                                      CuriosClientExtensions.loadRenderers());
  }
}
