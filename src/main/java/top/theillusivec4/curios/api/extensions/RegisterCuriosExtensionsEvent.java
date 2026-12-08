package top.theillusivec4.curios.api.extensions;

import org.jetbrains.annotations.NotNull;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import top.theillusivec4.curios.api.internal.CuriosServices;

/**
 * Allows registration of new behavior to various game objects used by Curios. Fired during mod
 * initialization.
 */
public class RegisterCuriosExtensionsEvent {

  public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
      listeners -> event -> {
        for (Listener listener : listeners) {
          listener.registerExtensions(event);
        }
      });

  public interface Listener {
    void registerExtensions(RegisterCuriosExtensionsEvent event);
  }

  public void registerSlotExtension(@NotNull ICurioSlotExtension extension, String... slotIds) {
    CuriosServices.EXTENSIONS.registerSlotExtension(extension, slotIds);
  }

  public boolean isSlotExtensionRegistered(String slotId) {
    return CuriosServices.EXTENSIONS.getSlotExtension(slotId) != null;
  }
}
