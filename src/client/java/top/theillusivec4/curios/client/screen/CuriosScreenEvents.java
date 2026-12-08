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

package top.theillusivec4.curios.client.screen;

import com.mojang.datafixers.util.Pair;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import top.theillusivec4.curios.client.screen.button.CuriosButton;
import top.theillusivec4.curios.config.CuriosClientConfig;

public class CuriosScreenEvents {

  private static boolean resolved;
  private static boolean broken;
  private static Field leftPosField;
  private static Field topPosField;
  private static Method addRenderableWidget;

  public static void register() {
    ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
      try {
        postScreenInit(screen);
      } catch (ReflectiveOperationException e) {
        if (!broken) {
          broken = true;
          top.theillusivec4.curios.CuriosConstants.LOG.warn(
              "Failed to add the Curios inventory button: {}", e.toString());
        }
      }
    });
  }

  private static void postScreenInit(Screen screen) throws ReflectiveOperationException {

    if (!CuriosClientConfig.CLIENT.enableButton.get()) {
      return;
    }

    if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
      AbstractContainerScreen<?> gui = (AbstractContainerScreen<?>) screen;
      boolean isCreative = screen instanceof CreativeModeInventoryScreen;
      Pair<Integer, Integer> offsets = CuriosScreen.getButtonOffset(isCreative);
      resolve();
      int x = offsets.getFirst();
      int y = offsets.getSecond();
      int size = isCreative ? 8 : 10;
      int yOffset = isCreative ? 67 : 81;
      addRenderableWidget.invoke(
          screen,
          new CuriosButton(gui, leftPosField.getInt(gui) + x - 2,
                           topPosField.getInt(gui) + y + yOffset, size, size,
                           isCreative ? CuriosButton.SMALL : CuriosButton.BIG));
    }
  }

  private static void resolve() throws ReflectiveOperationException {

    if (resolved) {
      return;
    }
    leftPosField = AbstractContainerScreen.class.getDeclaredField("leftPos");
    leftPosField.setAccessible(true);
    topPosField = AbstractContainerScreen.class.getDeclaredField("topPos");
    topPosField.setAccessible(true);
    addRenderableWidget =
        Screen.class.getDeclaredMethod("addRenderableWidget", GuiEventListener.class);
    addRenderableWidget.setAccessible(true);
    resolved = true;
  }
}
