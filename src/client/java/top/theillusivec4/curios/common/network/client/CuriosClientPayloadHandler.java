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

package top.theillusivec4.curios.common.network.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import top.theillusivec4.curios.common.network.server.SPacketBreak;
import top.theillusivec4.curios.common.network.server.SPacketGrabbedItem;
import top.theillusivec4.curios.common.network.server.SPacketPage;
import top.theillusivec4.curios.common.network.server.SPacketQuickMove;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncActiveState;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncCurios;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncData;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncModifiers;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncRender;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncStack;

public class CuriosClientPayloadHandler {

  public static void register() {
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncStack.TYPE,
                                                (payload, ctx) -> ctx.client().execute(
                                                    () -> CuriosClientPackets.handle(payload)));
    ClientPlayNetworking.registerGlobalReceiver(SPacketGrabbedItem.TYPE,
                                                (payload, ctx) -> ctx.client().execute(
                                                    () -> CuriosClientPackets.handle(payload)));
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncCurios.TYPE,
                                                (payload, ctx) -> ctx.client().execute(
                                                    () -> CuriosClientPackets.handle(payload)));
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncData.TYPE,
                                                (payload, ctx) -> ctx.client().execute(
                                                    () -> CuriosClientPackets.handle(payload)));
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncModifiers.TYPE,
                                                (payload, ctx) -> ctx.client().execute(
                                                    () -> CuriosClientPackets.handle(payload)));
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncRender.TYPE,
                                                (payload, ctx) -> ctx.client().execute(
                                                    () -> CuriosClientPackets.handle(payload)));
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncActiveState.TYPE,
                                                (payload, ctx) -> ctx.client().execute(
                                                    () -> CuriosClientPackets.handle(payload)));
    ClientPlayNetworking.registerGlobalReceiver(SPacketBreak.TYPE,
                                                (payload, ctx) -> ctx.client().execute(
                                                    () -> CuriosClientPackets.handle(payload)));
    ClientPlayNetworking.registerGlobalReceiver(SPacketPage.TYPE,
                                                (payload, ctx) -> ctx.client().execute(
                                                    () -> CuriosClientPackets.handle(payload)));
    ClientPlayNetworking.registerGlobalReceiver(SPacketQuickMove.TYPE,
                                                (payload, ctx) -> ctx.client().execute(
                                                    () -> CuriosClientPackets.handle(payload)));
  }

  private CuriosClientPayloadHandler() {
  }
}
