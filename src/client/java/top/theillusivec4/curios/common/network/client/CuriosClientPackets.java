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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.SlotModifiersUpdatedEvent;
import top.theillusivec4.curios.api.type.ICuriosMenu;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.client.screen.CuriosScreen;
import top.theillusivec4.curios.common.capability.CurioInventory;
import top.theillusivec4.curios.common.data.CuriosSlotResources;
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;
import top.theillusivec4.curios.common.inventory.container.CuriosMenu;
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
import top.theillusivec4.curios.CuriosConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class CuriosClientPackets {

  public static void handle(final SPacketQuickMove data) {
    Minecraft mc = Minecraft.getInstance();
    LocalPlayer clientPlayer = mc.player;

    if (clientPlayer != null
        && clientPlayer.containerMenu instanceof CuriosMenu container) {
      container.quickMoveStack(clientPlayer, data.moveIndex());
    }
  }

  public static void handle(final SPacketPage data) {
    Minecraft mc = Minecraft.getInstance();
    LocalPlayer clientPlayer = mc.player;
    Screen screen = mc.gui.screen();

    if (clientPlayer != null) {
      AbstractContainerMenu container = clientPlayer.containerMenu;

      if (container instanceof CuriosMenu && container.containerId == data.windowId()) {
        ((CuriosMenu) container).setPage(data.page());
      }
    }

    if (screen instanceof CuriosScreen curiosScreen) {
      curiosScreen.updateRenderButtons();
    }
  }

  public static void handle(final SPacketBreak data) {
    ClientLevel world = Minecraft.getInstance().level;

    if (world != null) {
      Entity entity = world.getEntity(data.entityId());

      if (entity instanceof LivingEntity livingEntity) {
        CuriosApi.getCuriosInventory(livingEntity)
            .flatMap(handler -> handler.getStacksHandler(data.curioId())).ifPresent(stacks -> {
              ItemStack stack = stacks.getStacks().getStackInSlot(data.slotId());
              Optional<ICurio> possibleCurio = CuriosApi.getCurio(stack);
              NonNullList<Boolean> renderStates = stacks.getRenders();
              possibleCurio.ifPresent(curio -> curio.curioBreak(
                  new SlotContext(data.curioId(), livingEntity, data.slotId(), false,
                                  renderStates.size() > data.slotId() && renderStates.get(
                                      data.slotId()))));

              if (possibleCurio.isEmpty()) {
                ICurio.playBreakAnimation(stack, livingEntity);
              }
            });
      }
    }
  }

  public static void handle(final SPacketSyncRender data) {
    ClientLevel world = Minecraft.getInstance().level;

    if (world != null) {
      Entity entity = world.getEntity(data.entityId());

      if (entity instanceof LivingEntity livingEntity) {
        CuriosApi.getCuriosInventory(livingEntity)
            .flatMap(handler -> handler.getStacksHandler(data.curioId()))
            .ifPresent(stacksHandler -> {
              int index = data.slotId();
              NonNullList<Boolean> renderStatuses = stacksHandler.getRenders();

              if (renderStatuses.size() > index) {
                renderStatuses.set(index, data.value());
              }
            });
      }
    }
  }

  public static void handle(final SPacketSyncModifiers data) {
    Minecraft mc = Minecraft.getInstance();
    ClientLevel world = mc.level;

    if (world != null) {
      Entity entity = world.getEntity(data.entityId);

      if (entity instanceof LivingEntity livingEntity) {
        CuriosApi.getCuriosInventory(livingEntity)
            .ifPresent(handler -> {
              Map<String, ICurioStacksHandler> curios = handler.getCurios();

              for (Map.Entry<String, CompoundTag> entry : data.updates.entrySet()) {
                String id = entry.getKey();
                ICurioStacksHandler stacksHandler = curios.get(id);

                if (stacksHandler != null) {
                  stacksHandler.applySyncTag(entry.getValue());
                }
              }

              if (!data.updates.isEmpty()) {
                SlotModifiersUpdatedEvent.EVENT.invoker().onSlotModifiersUpdated(
                    new SlotModifiersUpdatedEvent(livingEntity, data.updates.keySet()));
              }

              if (entity instanceof LocalPlayer localPlayer) {

                if (localPlayer.containerMenu instanceof ICuriosMenu curiosMenu) {
                  curiosMenu.resetSlots();
                }

                if (mc.gui.screen() instanceof CuriosScreen screen) {
                  screen.updateRenderButtons();
                }
              }
            });
      }
    }
  }

  private static long lastSyncRequestTick = -100;

  public static void handle(final SPacketSyncData data) {
    CuriosSlotResources.CLIENT.setSlots(data.slotResources().getSlots());
    CuriosSlotResources.CLIENT.setAllEntitySlots(data.slotResources().getAllEntitySlots());
    CuriosConstants.LOG.info("Received curio slot data: {} slot types, {} entity types",
                             data.slotResources().getSlots().size(),
                             data.slotResources().getAllEntitySlots().size());
  }

  private static void requestSyncIfNeeded(int entityId) {
    Minecraft mc = Minecraft.getInstance();

    if (mc.player == null || mc.level == null || mc.player.getId() != entityId) {
      return;
    }
    long now = mc.level.getGameTime();

    if (now - lastSyncRequestTick < 40) {
      return;
    }
    lastSyncRequestTick = now;
    ClientPlayNetworking.send(new CPacketRequestSync());
    CuriosConstants.LOG.warn("Curio sync could not be applied (id {}); requested a resync",
                             entityId);
  }

  public static void handle(final SPacketSyncCurios data) {
    ClientLevel world = Minecraft.getInstance().level;

    if (world == null) {
      return;
    }
    Entity entity = world.getEntity(data.entityId);

    if (!(entity instanceof LivingEntity livingEntity)) {
      requestSyncIfNeeded(data.entityId);
      return;
    }
    ICuriosItemHandler handler = CuriosApi.getCuriosInventoryOrNull(livingEntity);

    if (handler == null) {
      requestSyncIfNeeded(data.entityId);
      return;
    }
    Map<String, ICurioStacksHandler> stacks = new LinkedHashMap<>();
    CurioInventory inventory = ((AttachmentTarget) livingEntity)
        .getAttachedOrCreate(CuriosCapability.INVENTORY,
                             () -> new CurioInventory(livingEntity));

    for (Map.Entry<String, CompoundTag> entry : data.map.entrySet()) {
      ICurioStacksHandler stacksHandler =
          new CurioStacksHandler(inventory, entry.getKey());
      stacksHandler.applySyncTag(entry.getValue());
      stacks.put(entry.getKey(), stacksHandler);
    }
    handler.setCurios(stacks);

    if (entity instanceof LocalPlayer localPlayer) {
      CuriosConstants.LOG.info("Synced own curios: {} slot types", stacks.size());

      if (localPlayer.containerMenu instanceof ICuriosMenu curiosContainer) {
        curiosContainer.resetSlots();
      }
    }
  }

  public static void handle(final SPacketGrabbedItem data) {
    LocalPlayer clientPlayer = Minecraft.getInstance().player;

    if (clientPlayer != null) {
      clientPlayer.containerMenu.setCarried(data.stack().copy());
    }
  }

  public static void handle(final SPacketSyncStack data) {
    ClientLevel world = Minecraft.getInstance().level;

    if (world != null) {
      Entity entity = world.getEntity(data.entityId());

      if (entity instanceof LivingEntity livingEntity) {
        CuriosApi.getCuriosInventory(livingEntity)
            .flatMap(handler -> handler.getStacksHandler(data.curioId()))
            .ifPresent(stacksHandler -> {
              ItemStack stack = data.stack().copy();
              CompoundTag compoundNBT = data.compoundTag();
              int slot = data.slotId();
              boolean cosmetic = SPacketSyncStack.HandlerType.fromValue(data.handlerType()) ==
                  SPacketSyncStack.HandlerType.COSMETIC;

              if (!compoundNBT.isEmpty()) {
                NonNullList<Boolean> renderStates = stacksHandler.getRenders();
                CuriosApi.getCurio(stack).ifPresent(curio -> curio.readSyncData(
                    new SlotContext(data.curioId(), livingEntity, slot, cosmetic,
                                    renderStates.size() > slot && renderStates.get(slot)),
                    compoundNBT));
              }

              if (cosmetic) {
                stacksHandler.getCosmeticStacks().setStackInSlot(slot, stack);
              } else {
                stacksHandler.getStacks().setStackInSlot(slot, stack);
              }
            });
      }
    }
  }

  public static void handle(SPacketSyncActiveState data) {
    ClientLevel world = Minecraft.getInstance().level;

    if (world != null) {
      Entity entity = world.getEntity(data.entityId());

      if (entity instanceof LivingEntity livingEntity) {
        CuriosApi.getCuriosInventory(livingEntity)
            .flatMap(handler -> handler.getStacksHandler(data.curioId()))
            .ifPresent(
                stacksHandler -> {
                  int index = data.slotId();
                  NonNullList<Boolean> functionStatuses = stacksHandler.getActiveStates();

                  if (functionStatuses.size() > index) {
                    functionStatuses.set(index, data.value());
                  }
                });
      }
    }
  }
}
