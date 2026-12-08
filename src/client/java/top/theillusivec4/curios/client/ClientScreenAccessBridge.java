package top.theillusivec4.curios.client;

import java.lang.reflect.Field;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public final class ClientScreenAccessBridge {

  private static boolean resolved;
  private static Field leftPos;
  private static Field topPos;

  public static int left(AbstractContainerScreen<?> screen) {
    try {
      resolve();
      return leftPos.getInt(screen);
    } catch (ReflectiveOperationException e) {
      return 0;
    }
  }

  public static int top(AbstractContainerScreen<?> screen) {
    try {
      resolve();
      return topPos.getInt(screen);
    } catch (ReflectiveOperationException e) {
      return 0;
    }
  }

  private static void resolve() throws ReflectiveOperationException {
    if (resolved) {
      return;
    }
    leftPos = AbstractContainerScreen.class.getDeclaredField("leftPos");
    leftPos.setAccessible(true);
    topPos = AbstractContainerScreen.class.getDeclaredField("topPos");
    topPos.setAccessible(true);
    resolved = true;
  }

  private ClientScreenAccessBridge() {
  }
}
