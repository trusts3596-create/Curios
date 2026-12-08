package top.theillusivec4.curios.api;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.internal.CuriosServices;
import top.theillusivec4.curios.api.type.ISlotType;

public final class CuriosSlotTypes {

  public static ISlotType getSlotType(String id) {
    return getSlotType(id, CuriosEnvironment.isClient());
  }

  public static ISlotType getSlotType(String id, boolean isClient) {
    return getSlotTypes(isClient).get(id);
  }

  public static Map<String, ISlotType> getSlotTypes() {
    return getSlotTypes(CuriosEnvironment.isClient());
  }

  public static Map<String, ISlotType> getSlotTypes(boolean isClient) {
    return CuriosServices.SLOTS.getSlotTypes(isClient);
  }

  public static Map<String, ISlotType> getItemSlotTypes(ItemStack stack, boolean isClient) {
    return CuriosServices.SLOTS.getSlotTypes(stack, isClient);
  }

  public static Map<String, ISlotType> getItemSlotTypes(ItemStack stack,
                                                        LivingEntity livingEntity) {
    return CuriosServices.SLOTS.getSlotTypes(stack, livingEntity);
  }

  public static Map<String, ISlotType> getDefaultPlayerSlotTypes(boolean isClient) {
    return getDefaultEntitySlotTypes(EntityTypes.PLAYER, isClient);
  }

  public static Map<String, ISlotType> getDefaultEntitySlotTypes(EntityType<?> entityType,
                                                                 boolean isClient) {
    return CuriosServices.SLOTS.getSlotTypes(entityType, isClient);
  }

  public static Map<String, ISlotType> getDefaultEntitySlotTypes(LivingEntity livingEntity) {
    return CuriosServices.SLOTS.getSlotTypes(livingEntity);
  }

  public static void registerPredicate(Identifier resourceLocation,
                                       BiPredicate<SlotContext, ItemStack> slotContent) {
    CuriosServices.SLOTS.registerPredicate(resourceLocation, slotContent);
  }

  public static BiPredicate<SlotContext, ItemStack> getPredicate(
      Identifier resourceLocation) {
    return CuriosServices.SLOTS.getPredicate(resourceLocation);
  }

  public static Map<Identifier, BiPredicate<SlotContext, ItemStack>> getPredicates() {
    return CuriosServices.SLOTS.getPredicates();
  }

  public static boolean testPredicates(SlotContext slotContent, ItemStack stack,
                                       Set<Identifier> locations) {

    for (Identifier resourceLocation : locations) {
      BiPredicate<SlotContext, ItemStack> predicate = getPredicate(resourceLocation);

      if (predicate != null && predicate.test(slotContent, stack)) {
        return true;
      }
    }
    return false;
  }

  public enum Preset {
    BACK,
    BELT,
    BODY,
    BRACELET,
    CHARM,
    CURIO,
    FEET,
    HANDS,
    HEAD,
    NECKLACE,
    RING;

    public String id() {
      return this.toString().toLowerCase(Locale.ROOT);
    }
  }
}
