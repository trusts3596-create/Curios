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

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.Vec3;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.CuriosResources;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.type.ISlotType;

public interface ICurio {

  ItemStack getStack();

  default void curioTick(SlotContext slotContext) {
  }

  default void onEquip(SlotContext slotContext, ItemStack prevStack) {
  }

  default void onStateChange(SlotContext slotContent, ItemStack prevStack) {
  }

  default void onUnequip(SlotContext slotContext, ItemStack newStack) {
  }

  default boolean canEquip(SlotContext slotContext) {
    return true;
  }

  default boolean canUnequip(SlotContext slotContext) {
    return true;
  }

  default List<Component> getSlotsTooltip(List<Component> tooltips, Item.TooltipContext context) {
    return tooltips;
  }

  default CurioAttributeModifiers getDefaultCurioAttributeModifiers() {
    Map<String, ISlotType> slots = CuriosSlotTypes.getItemSlotTypes(this.getStack(), true);
    CurioAttributeModifiers.Builder builder = CurioAttributeModifiers.builder();

    for (String slot : slots.keySet()) {
      SlotContext slotContext = new SlotContext(slot, null, -1, false, true);
      this.getAttributeModifiers(slotContext, CuriosResources.resource(slot))
          .forEach((attributeHolder, attributeModifier) ->
                       builder.addModifier(attributeHolder, attributeModifier, slot));
    }
    return builder.build();
  }

  @Deprecated(forRemoval = true)
  default Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(
      SlotContext slotContext, Identifier id) {
    return LinkedHashMultimap.create();
  }

  default void onEquipFromUse(SlotContext slotContext) {
    LivingEntity livingEntity = slotContext.entity();

    if (livingEntity != null) {
      SoundInfo soundInfo = getEquipSound(slotContext);
      livingEntity.level().playSound(livingEntity,
                                     livingEntity.blockPosition(),
                                     soundInfo.soundEvent(),
                                     livingEntity.getSoundSource(),
                                     soundInfo.volume(),
                                     soundInfo.pitch());
    }
  }

  @NotNull
  default SoundInfo getEquipSound(SlotContext slotContext) {
    return new SoundInfo(SoundEvents.ARMOR_EQUIP_GENERIC.value(), 1.0f, 1.0f);
  }

  default boolean canEquipFromUse(SlotContext slotContext) {
    return false;
  }

  default void curioBreak(SlotContext slotContext) {
    playBreakAnimation(getStack(), slotContext.entity());
  }

  default boolean canSync(SlotContext slotContext) {
    return false;
  }

  @NotNull
  default CompoundTag writeSyncData(SlotContext slotContext) {
    return new CompoundTag();
  }

  default void readSyncData(SlotContext slotContext, CompoundTag compound) {
  }

  @NotNull
  default DropRule getDropRule(SlotContext slotContext, DamageSource source, boolean recentlyHit) {
    return DropRule.DEFAULT;
  }

  default List<Component> getAttributesTooltip(List<Component> tooltips,
                                               Item.TooltipContext context) {
    return tooltips;
  }

  default int getFortuneLevel(SlotContext slotContext, @Nullable LootContext lootContext) {

    if (slotContext.entity() == null) {
      return 0;
    }
    return EnchantmentHelper.getItemEnchantmentLevel(
        slotContext.entity().level().holderLookup(Registries.ENCHANTMENT)
            .getOrThrow(Enchantments.FORTUNE), this.getStack());
  }

  default int getLootingLevel(SlotContext slotContext, @Nullable LootContext lootContext) {

    if (slotContext.entity() == null) {
      return 0;
    }
    return EnchantmentHelper.getItemEnchantmentLevel(
        slotContext.entity().level().holderLookup(Registries.ENCHANTMENT)
            .getOrThrow(Enchantments.LOOTING), this.getStack());
  }

  default boolean makesPiglinsNeutral(SlotContext slotContext) {
    return false;
  }

  default boolean canWalkOnPowderedSnow(SlotContext slotContext) {
    return false;
  }

  default boolean isEnderMask(SlotContext slotContext, Enderman enderMan) {
    return false;
  }

  static void playBreakAnimation(ItemStack stack, LivingEntity livingEntity) {

    if (stack.isEmpty() || livingEntity == null) {
      return;
    }

    if (!livingEntity.isSilent()) {
      livingEntity.level()
          .playLocalSound(livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                          SoundEvents.ITEM_BREAK.value(), livingEntity.getSoundSource(), 0.8F,
                          0.8F + livingEntity.level().getRandom().nextFloat() * 0.4F, false);
    }

    for (int i = 0; i < 5; ++i) {
      Vec3 vec3d = new Vec3((livingEntity.getRandom().nextFloat() - 0.5D) * 0.1D,
                            Math.random() * 0.1D + 0.1D, 0.0D);
      vec3d = vec3d.xRot(-livingEntity.getXRot() * ((float) Math.PI / 180F));
      vec3d = vec3d.yRot(-livingEntity.getYRot() * ((float) Math.PI / 180F));
      double d0 = (-livingEntity.getRandom().nextFloat()) * 0.6D - 0.3D;
      Vec3 vec3d1 = new Vec3((livingEntity.getRandom().nextFloat() - 0.5D) * 0.3D,
                             d0, 0.6D);
      vec3d1 = vec3d1.xRot(-livingEntity.getXRot() * ((float) Math.PI / 180F));
      vec3d1 = vec3d1.yRot(-livingEntity.getYRot() * ((float) Math.PI / 180F));
      vec3d1 = vec3d1.add(livingEntity.getX(),
                          livingEntity.getY() + livingEntity.getEyeHeight(), livingEntity.getZ());
      livingEntity.level()
          .addParticle(
              new ItemParticleOption(ParticleTypes.ITEM,
                                     ItemStackTemplate.fromNonEmptyStack(stack)),
              vec3d1.x, vec3d1.y, vec3d1.z, vec3d.x, vec3d.y + 0.05D, vec3d.z);
    }
  }

  record SoundInfo(SoundEvent soundEvent, float volume, float pitch) {
  }
}
