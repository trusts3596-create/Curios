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

package top.theillusivec4.curios.common;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import top.theillusivec4.curios.CuriosConstants;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.SlotAttribute;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import top.theillusivec4.curios.api.event.CurioDropsEvent;
import top.theillusivec4.curios.api.event.DropRulesEvent;
import top.theillusivec4.curios.api.type.ICuriosMenu;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import top.theillusivec4.curios.common.capability.CurioInventory;
import top.theillusivec4.curios.common.data.CuriosSlotResources;
import top.theillusivec4.curios.common.inventory.container.CuriosMenu;
import top.theillusivec4.curios.common.network.CuriosNetworking;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncCurios;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncData;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncModifiers;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncStack;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncStack.HandlerType;
import top.theillusivec4.curios.config.CuriosConfig;

public class CuriosCommonEvents {

  private static final Set<java.util.UUID> PENDING_INITIAL_SYNC = new HashSet<>();

  public static void register() {
    ServerLifecycleEvents.SERVER_STARTED.register(CuriosCommonEvents::onServerStarted);
    ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
      // Only rebuild slot configuration when datapacks actually (re)load, never on
      // ordinary joins/menu opens/resyncs: loadInventoryConfiguration drops stacks
      // that fail validation into the world, so running it on every sync ejects curios.
      if (!joined) {
        ICuriosItemHandler inventory = CuriosApi.getCuriosInventoryOrNull(player);

        if (inventory != null) {
          inventory.loadDatapacks();
        }
      }
      CuriosCommonEvents.syncPlayerData(player);
    });
    ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(
        (server, resourceManager, success) -> {
          if (success) {
            CuriosSlotResources.SERVER.populateData(server.registryAccess());

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
              syncPlayerData(player);
            }
          }
        });
    ServerTickEvents.END_SERVER_TICK.register(server -> {
      if (PENDING_INITIAL_SYNC.isEmpty()) {
        return;
      }
      java.util.Iterator<java.util.UUID> it = PENDING_INITIAL_SYNC.iterator();

      while (it.hasNext()) {
        ServerPlayer player = server.getPlayerList().getPlayer(it.next());

        if (player == null) {
          it.remove();
        } else if (player.tickCount >= 1) {
          syncPlayerData(player);

          if (player.containerMenu instanceof ICuriosMenu curiosMenu) {
            curiosMenu.resetSlots();
          }
          it.remove();
        }
      }
    });
    ServerLivingEntityEventsHolder.registerDrops();
    UseItemCallback.EVENT.register((player, level, hand) ->
                                       CuriosCommonEvents.curioRightClick(player, hand));
  }

  private static void onServerStarted(MinecraftServer server) {
    CuriosSlotResources.SERVER.populateData(server.registryAccess());

    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      syncPlayerData(player);
    }
  }

  public static void syncPlayerData(ServerPlayer player) {
    SPacketSyncData.send(player);
    ICuriosItemHandler inventory = CuriosApi.getCuriosInventoryOrNull(player);

    if (inventory != null) {
      CuriosNetworking.sendToPlayer(player,
                                    new SPacketSyncCurios(player.getId(), inventory.getCurios()));
      CuriosConstants.LOG.debug("Synced {} curio slot types to {}",
                                inventory.getCurios().size(), player.getName().getString());

      if (player.containerMenu instanceof ICuriosMenu curiosContainer) {
        curiosContainer.resetSlots();
      }
    }
  }

  private static InteractionResult curioRightClick(Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    Optional<ICurio> curio = CuriosApi.getCurio(stack);

    if (curio.isEmpty()) {
      return InteractionResult.PASS;
    }
    ICuriosItemHandler handler = CuriosApi.getCuriosInventoryOrNull(player);

    if (handler == null) {
      return InteractionResult.PASS;
    }
    Map<String, ICurioStacksHandler> curios = handler.getCurios();
    Pair<IDynamicStackHandler, SlotContext> firstSlot = null;

    for (Map.Entry<String, ICurioStacksHandler> entry : curios.entrySet()) {
      IDynamicStackHandler stackHandler = entry.getValue().getStacks();
      NonNullList<Boolean> activeStates = entry.getValue().getActiveStates();

      for (int i = 0; i < stackHandler.getSlots(); i++) {
        boolean active = activeStates.size() > i && activeStates.get(i);

        if (!active) {
          continue;
        }
        String id = entry.getKey();
        NonNullList<Boolean> renderStates = entry.getValue().getRenders();
        SlotContext slotContext = new SlotContext(id, player, i, false,
                                                  renderStates.size() > i && renderStates.get(i));

        if (stackHandler.isValid(i, stack) && curio.get().canEquipFromUse(slotContext)) {
          ItemStack present = stackHandler.getStackInSlot(i);

          if (present.isEmpty()) {
            stackHandler.setStackInSlot(i, stack.copy());
            curio.get().onEquipFromUse(slotContext);

            if (!player.isCreative()) {
              int count = stack.getCount();
              stack.shrink(count);
            }
            return player.level().isClientSide() ? InteractionResult.SUCCESS :
                   InteractionResult.SUCCESS_SERVER;
          } else if (firstSlot == null) {
            firstSlot = new Pair<>(stackHandler, slotContext);
          }
        }
      }
    }

    if (firstSlot != null) {
      IDynamicStackHandler stackHandler = firstSlot.getFirst();
      SlotContext slotContext = firstSlot.getSecond();
      int i = slotContext.index();
      ItemStack present = stackHandler.getStackInSlot(i);
      stackHandler.setStackInSlot(i, stack.copy());
      curio.get().onEquipFromUse(slotContext);
      player.setItemInHand(hand, present.copy());
      return player.level().isClientSide() ? InteractionResult.SUCCESS :
             InteractionResult.SUCCESS_SERVER;
    }
    return InteractionResult.PASS;
  }

  public static void livingDrops(LivingEntity livingEntity,
                                 net.minecraft.world.damagesource.DamageSource source,
                                 boolean recentlyHit) {

    if (livingEntity.isSpectator()) {
      return;
    }
    ICuriosItemHandler handler = CuriosApi.getCuriosInventoryOrNull(livingEntity);

    if (handler == null) {
      return;
    }
    Collection<ItemStack> curioDrops = new ArrayList<>();
    DropRulesEvent dropRulesEvent = new DropRulesEvent(livingEntity, handler, source, 0,
                                                        recentlyHit);
    DropRulesEvent.EVENT.invoker().gatherDropRules(dropRulesEvent);
    List<Pair<java.util.function.Predicate<ItemStack>, DropRule>> dropRules =
        dropRulesEvent.getOverrides();
    boolean keepInventory = false;

    if (livingEntity instanceof Player
        && livingEntity.level() instanceof ServerLevel serverLevel) {
      keepInventory = serverLevel.getGameRules().get(GameRules.KEEP_INVENTORY);

      if (CuriosConfig.SERVER.keepCurios.get() != CuriosConfig.KeepCurios.DEFAULT) {
        keepInventory = CuriosConfig.SERVER.keepCurios.get() == CuriosConfig.KeepCurios.ON;
      }
    }
    final boolean finalKeepInventory = keepInventory;

    if (!finalKeepInventory) {
      handler.getCurios().forEach((id, stacksHandler) -> {
        collectDrops(id, livingEntity, dropRules, stacksHandler.getRenders(),
                     stacksHandler.getStacks(), false, curioDrops, finalKeepInventory, source,
                     recentlyHit);
        collectDrops(id, livingEntity, dropRules, stacksHandler.getRenders(),
                     stacksHandler.getCosmeticStacks(), true, curioDrops, finalKeepInventory,
                     source, recentlyHit);
      });
    }
    Collection<ItemEntity> itemEntities = new ArrayList<>();
    List<ItemEntity> canceled = new ArrayList<>();

    for (ItemStack stack : curioDrops) {
      if (!stack.isEmpty()) {
        itemEntities.add(getDroppedItem(stack, livingEntity));
      }
    }
    CurioDropsEvent dropsEvent = new CurioDropsEvent(livingEntity, handler, source, itemEntities, 0,
                                                     recentlyHit);
    CurioDropsEvent.EVENT.invoker().onCurioDrops(dropsEvent);

    if (dropsEvent.isCanceled()) {
      return;
    }

    for (ItemEntity itemEntity : itemEntities) {
      if (livingEntity.level() instanceof ServerLevel serverLevel) {
        serverLevel.addFreshEntity(itemEntity);
      }
    }
  }

  private static void collectDrops(String identifier, LivingEntity livingEntity,
                                   List<Pair<java.util.function.Predicate<ItemStack>, DropRule>> dropRules,
                                   NonNullList<Boolean> renders, IDynamicStackHandler stacks,
                                   boolean cosmetic, Collection<ItemStack> drops,
                                   boolean keepInventory,
                                   net.minecraft.world.damagesource.DamageSource damageSource,
                                   boolean wasRecentlyHit) {

    for (int i = 0; i < stacks.getSlots(); i++) {
      ItemStack stack = stacks.getStackInSlot(i);
      SlotContext slotContext = new SlotContext(identifier, livingEntity, i, cosmetic,
                                                renders.size() > i && renders.get(i));

      if (!stack.isEmpty()) {
        DropRule dropRuleOverride = null;

        for (Pair<java.util.function.Predicate<ItemStack>, DropRule> override : dropRules) {

          if (override.getFirst().test(stack)) {
            dropRuleOverride = override.getSecond();
          }
        }
        DropRule dropRule = dropRuleOverride != null ? dropRuleOverride :
                            CuriosApi.getCurio(stack)
                                .map(curio -> curio.getDropRule(slotContext, damageSource,
                                                                wasRecentlyHit))
                                .orElse(DropRule.DEFAULT);

        if (dropRule == DropRule.DEFAULT) {
          ISlotType slotType = ISlotType.get(identifier);

          if (slotType != null) {
            dropRule = slotType.getDropRule();
          }
        }

        if ((dropRule == DropRule.DEFAULT && keepInventory) || dropRule == DropRule.ALWAYS_KEEP) {
          continue;
        }

        if (!EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP) &&
            dropRule != DropRule.DESTROY) {
          drops.add(stack.copy());
        }
        stacks.setStackInSlot(i, ItemStack.EMPTY);
      }
    }
  }

  private static ItemEntity getDroppedItem(ItemStack droppedItem, LivingEntity livingEntity) {
    double d0 = livingEntity.getY() - 0.30000001192092896D + livingEntity.getEyeHeight();
    ItemEntity entityitem = new ItemEntity(livingEntity.level(), livingEntity.getX(), d0,
                                            livingEntity.getZ(), droppedItem);
    entityitem.setPickUpDelay(40);
    float f = livingEntity.level().getRandom().nextFloat() * 0.5F;
    float f1 = livingEntity.level().getRandom().nextFloat() * ((float) Math.PI * 2F);
    entityitem.setDeltaMovement((-Mth.sin(f1) * f), 0.20000000298023224D, (Mth.cos(f1) * f));
    return entityitem;
  }

  public static void equipmentChanged(LivingEntity entity, EquipmentSlot slot, ItemStack from,
                                      ItemStack to) {

    if (entity.level().isClientSide()) {
      return;
    }
    ICuriosItemHandler inv = CuriosApi.getCuriosInventoryOrNull(entity);

    if (inv == null) {
      return;
    }

    if (!from.isEmpty()) {
      Multimap<String, AttributeModifier> slots = HashMultimap.create();
      from.forEachModifier(slot, (att, modifier) -> {

        if (att.value() instanceof SlotAttribute wrapper) {
          slots.putAll(wrapper.id(), Collections.singleton(modifier));
        }
      });
      inv.removeSlotModifiers(slots);
    }

    if (!to.isEmpty()) {
      Multimap<String, AttributeModifier> slots = HashMultimap.create();
      to.forEachModifier(slot, (att, modifier) -> {

        if (att.value() instanceof SlotAttribute wrapper) {
          slots.putAll(wrapper.id(), Collections.singleton(modifier));
        }
      });
      inv.addTransientSlotModifiers(slots);
    }
  }

  public static void tickEntity(LivingEntity livingEntity) {
    ICuriosItemHandler handler = CuriosApi.getCuriosInventoryOrNull(livingEntity);

    if (handler == null) {
      return;
    }
    boolean isClientSide = livingEntity.level().isClientSide();

    if (!isClientSide) {
      if (livingEntity instanceof Player player
          && player.containerMenu instanceof CuriosMenu curiosMenu) {
        curiosMenu.checkQuickMove();
      }
      handler.handleInvalidStacks();
    }
    Map<String, ICurioStacksHandler> curios = handler.getCurios();

    for (Map.Entry<String, ICurioStacksHandler> entry : curios.entrySet()) {
      ICurioStacksHandler stacksHandler = entry.getValue();
      String identifier = entry.getKey();
      IDynamicStackHandler stackHandler = stacksHandler.getStacks();
      IDynamicStackHandler cosmeticStackHandler = stacksHandler.getCosmeticStacks();
      NonNullList<Boolean> renderStates = stacksHandler.getRenders();

      for (int i = 0; i < stacksHandler.getSlots(); i++) {
        stacksHandler.updateActiveState(i);
        NonNullList<Boolean> activeStates = stacksHandler.getActiveStates();
        boolean functional = activeStates.size() > i && activeStates.get(i);
        SlotContext slotContext = new SlotContext(identifier, livingEntity, i, false,
                                                  renderStates.size() > i && renderStates.get(i));
        ItemStack stack = stackHandler.getStackInSlot(i);
        Optional<ICurio> currentCurio = CuriosApi.getCurio(stack);

        if (functional && !stack.isEmpty()) {
          stack.inventoryTick(livingEntity.level(), livingEntity, null);
          currentCurio.ifPresent(curio -> curio.curioTick(slotContext));
        }

        if (!isClientSide) {
          ItemStack prevStack = stackHandler.getPreviousStackInSlot(i);

          if (!ItemStack.matches(stack, prevStack)) {
            boolean flag = false;
            Optional<ICurio> prevCurio = CuriosApi.getCurio(prevStack);
            syncCurios(livingEntity, stack, currentCurio, prevCurio, identifier, i, false,
                       renderStates.size() > i && renderStates.get(i), HandlerType.EQUIPMENT);

            if (functional) {
              CurioChangeEvent changeEvent;

              if (ItemStack.isSameItem(stack, prevStack)) {
                flag = true;
                changeEvent =
                    new CurioChangeEvent.State(livingEntity, slotContext, prevStack, stack);
              } else {
                changeEvent =
                    new CurioChangeEvent.Item(livingEntity, slotContext, prevStack, stack);
              }
              CurioChangeEvent.EVENT.invoker().onChange(changeEvent);
              AttributeMap attributeMap = livingEntity.getAttributes();
              final boolean isStateChange = flag;

              if (!prevStack.isEmpty()) {
                ICurioItem
                    .forEachModifier(prevStack, slotContext,
                        (attributeHolder, attributeModifier) -> {

                          if (attributeHolder.value() instanceof SlotAttribute slotAttribute) {
                            handler.removeSlotModifier(
                                slotAttribute.id(),
                                attributeModifier.id());
                          } else {
                            AttributeInstance instance =
                                attributeMap.getInstance(attributeHolder);

                            if (instance != null) {
                              instance.removeModifier(attributeModifier);
                            }
                          }
                        });
                prevCurio.ifPresent(curio -> {

                  if (!isStateChange) {
                    curio.onUnequip(slotContext, stack);
                  }
                });
              }

              if (!stack.isEmpty()) {
                ICurioItem
                    .forEachModifier(stack, slotContext,
                        (attributeHolder, attributeModifier) -> {

                          if (attributeHolder.value() instanceof SlotAttribute slotAttribute) {
                            handler.addTransientSlotModifier(
                                slotAttribute.id(),
                                attributeModifier.id(), attributeModifier.amount(),
                                attributeModifier.operation());
                          } else {
                            AttributeInstance instance =
                                attributeMap.getInstance(attributeHolder);

                            if (instance != null) {
                              instance.addOrUpdateTransientModifier(
                                  attributeModifier);
                            }
                          }
                        });
                currentCurio.ifPresent(curio -> {

                  if (isStateChange) {
                    curio.onStateChange(slotContext, prevStack);
                  } else {
                    curio.onEquip(slotContext, prevStack);
                  }
                });
              }
            }
            stackHandler.setPreviousStackInSlot(i, stack.copy());
          }
          ItemStack cosmeticStack = cosmeticStackHandler.getStackInSlot(i);
          ItemStack prevCosmeticStack = cosmeticStackHandler.getPreviousStackInSlot(i);

          if (!ItemStack.matches(cosmeticStack, prevCosmeticStack)) {
            syncCurios(livingEntity, cosmeticStack, CuriosApi.getCurio(cosmeticStack),
                       CuriosApi.getCurio(prevCosmeticStack), identifier, i, true, true,
                       HandlerType.COSMETIC);
            cosmeticStackHandler.setPreviousStackInSlot(i, cosmeticStack.copy());
          }
        }
      }
    }

    if (!isClientSide) {
      handler.clearCachedSlotModifiers();
      Set<ICurioStacksHandler> updates = handler.getUpdatingInventories();

      if (!updates.isEmpty()) {
        CuriosNetworking.sendToTrackingAndSelf(livingEntity,
                                               new SPacketSyncModifiers(
                                                   livingEntity.getId(),
                                                   updates));
        updates.clear();
      }
    }
  }

  private static void syncCurios(LivingEntity livingEntity, ItemStack stack,
                                 Optional<ICurio> currentCurio, Optional<ICurio> prevCurio,
                                 String identifier, int index, boolean cosmetic, boolean visible,
                                 HandlerType type) {
    SlotContext slotContext = new SlotContext(identifier, livingEntity, index, cosmetic, visible);
    boolean syncable = currentCurio.map(curio -> curio.canSync(slotContext)).orElse(false) ||
        prevCurio.map(curio -> curio.canSync(slotContext)).orElse(false);
    CompoundTag syncTag = syncable ?
        currentCurio.map(curio -> curio.writeSyncData(slotContext))
            .orElse(new CompoundTag()) :
        new CompoundTag();
    CuriosNetworking.sendToTrackingAndSelf(livingEntity,
                                           new SPacketSyncStack(livingEntity.getId(),
                                               identifier, index,
                                               stack, type.ordinal(),
                                               syncTag));
  }

  private static final class ServerLivingEntityEventsHolder {

    private static void registerDrops() {
      net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register(
          (entity, source) -> {
            livingDrops(entity, source, true);
          });
      net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.COPY_FROM.register(
          CuriosCommonEvents::copyCurioInventory);
      net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.JOIN.register(player -> {
        PENDING_INITIAL_SYNC.add(player.getUUID());
        syncPlayerData(player);
      });
      net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AFTER_RESPAWN.register(
          (oldPlayer, newPlayer, alive) -> PENDING_INITIAL_SYNC.add(newPlayer.getUUID()));
    }
  }

  private static void copyCurioInventory(ServerPlayer oldPlayer, ServerPlayer newPlayer,
                                         boolean alive) {
    CurioInventory oldInventory =
        ((AttachmentTarget) oldPlayer).getAttached(CuriosCapability.INVENTORY);

    if (oldInventory == null) {
      return;
    }
    CompoundTag tag;

    try (ProblemReporter.ScopedCollector reporter =
             new ProblemReporter.ScopedCollector(oldPlayer.problemPath(), CuriosConstants.LOG)) {
      TagValueOutput output =
          TagValueOutput.createWithContext(reporter, oldPlayer.registryAccess());
      oldInventory.serialize(output);
      tag = output.buildResult();
    }
    CurioInventory newInventory = ((AttachmentTarget) newPlayer).getAttachedOrCreate(
        CuriosCapability.INVENTORY, () -> new CurioInventory(newPlayer));

    try (ProblemReporter.ScopedCollector reporter =
             new ProblemReporter.ScopedCollector(newPlayer.problemPath(), CuriosConstants.LOG)) {
      newInventory.deserialize(TagValueInput.create(reporter, newPlayer.registryAccess(), tag));
    }
    PENDING_INITIAL_SYNC.add(newPlayer.getUUID());
    CuriosConstants.LOG.debug("Copied {} curio slot types from {} to {} (alive={})",
                              newInventory.asMap().size(),
                              oldPlayer.getName().getString(),
                              newPlayer.getName().getString(), alive);
  }

  private static final org.slf4j.Logger LOG = CuriosConstants.LOG;

  static {
    // keep the class loaded early for mixin sanity
    LOG.debug("Curios common events loaded");
  }
}
