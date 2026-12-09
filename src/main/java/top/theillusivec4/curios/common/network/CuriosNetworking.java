package top.theillusivec4.curios.common.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.common.network.client.CPacketDestroy;
import top.theillusivec4.curios.common.network.client.CPacketOpenCurios;
import top.theillusivec4.curios.common.network.client.CPacketOpenVanilla;
import top.theillusivec4.curios.common.network.client.CPacketPage;
import top.theillusivec4.curios.common.network.client.CPacketRequestSync;
import top.theillusivec4.curios.common.network.client.CPacketToggleCosmetics;
import top.theillusivec4.curios.common.network.client.CPacketToggleRender;
import top.theillusivec4.curios.common.network.server.CuriosServerPayloadHandler;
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

public final class CuriosNetworking {

  public static void register() {
    PayloadTypeRegistry.serverboundPlay().register(CPacketDestroy.TYPE, CPacketDestroy.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketOpenCurios.TYPE,
                                                  CPacketOpenCurios.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketOpenVanilla.TYPE,
                                                  CPacketOpenVanilla.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketPage.TYPE, CPacketPage.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketToggleRender.TYPE,
                                                  CPacketToggleRender.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketToggleCosmetics.TYPE,
                                                  CPacketToggleCosmetics.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketRequestSync.TYPE,
                                                  CPacketRequestSync.STREAM_CODEC);

    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncStack.TYPE,
                                                  SPacketSyncStack.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketGrabbedItem.TYPE,
                                                  SPacketGrabbedItem.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncCurios.TYPE,
                                                  SPacketSyncCurios.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncData.TYPE,
                                                  SPacketSyncData.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncModifiers.TYPE,
                                                  SPacketSyncModifiers.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncRender.TYPE,
                                                  SPacketSyncRender.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncActiveState.TYPE,
                                                  SPacketSyncActiveState.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketBreak.TYPE, SPacketBreak.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketPage.TYPE, SPacketPage.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketQuickMove.TYPE,
                                                  SPacketQuickMove.STREAM_CODEC);

    CuriosServerPayloadHandler.getInstance().register();
  }

  public static void sendToTrackingAndSelf(LivingEntity livingEntity,
                                          CustomPacketPayload payload) {

    if (livingEntity == null || !(livingEntity.level() instanceof ServerLevel serverLevel)) {
      return;
    }

    for (ServerPlayer player : PlayerLookup.tracking(livingEntity)) {
      ServerPlayNetworking.send(player, payload);
    }

    if (livingEntity instanceof ServerPlayer serverPlayer) {
      ServerPlayNetworking.send(serverPlayer, payload);
    }
  }

  public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
    ServerPlayNetworking.send(player, payload);
  }

  public static void sendToTracking(Entity entity, CustomPacketPayload payload) {

    if (entity == null || !(entity.level() instanceof ServerLevel serverLevel)) {
      return;
    }

    for (ServerPlayer player : PlayerLookup.tracking(entity)) {
      ServerPlayNetworking.send(player, payload);
    }
  }

  private CuriosNetworking() {
  }
}
