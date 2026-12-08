package top.theillusivec4.curios.api.common;

import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

/**
 * Hooks for firing events and other logic in Curios that occurs both client-side and server-side.
 */
public class CuriosCommonHooks {

  public static CurioAttributeModifiers computeModifiedAttributes(
      ItemStack stack, CurioAttributeModifiers defaultModifiers) {
    CurioAttributeModifierEvent event = new CurioAttributeModifierEvent(stack, defaultModifiers);
    CurioAttributeModifierEvent.EVENT.invoker().onAttributeModifier(event);
    return event.build();
  }
}
