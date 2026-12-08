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

package top.theillusivec4.curios.client.screen.button;

import com.mojang.datafixers.util.Pair;
import org.jetbrains.annotations.NotNull;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosResources;
import top.theillusivec4.curios.client.screen.CuriosScreen;
import top.theillusivec4.curios.common.network.client.CPacketOpenCurios;
import top.theillusivec4.curios.common.network.client.CPacketOpenVanilla;

public class CuriosButton extends ImageButton {

  public static final WidgetSprites BIG =
      new WidgetSprites(CuriosResources.resource("button"),
                        CuriosResources.resource("button_highlighted"));
  public static final WidgetSprites SMALL =
      new WidgetSprites(CuriosResources.resource("button_small"),
                        CuriosResources.resource("button_small_highlighted"));

  private final AbstractContainerScreen<?> parentGui;

  public CuriosButton(AbstractContainerScreen<?> parentGui, int xIn, int yIn, int widthIn,
                      int heightIn,
                      WidgetSprites sprites) {
    super(xIn, yIn, widthIn, heightIn, sprites,
          (button) -> {
            Minecraft mc = Minecraft.getInstance();

            if (mc.player != null) {
              ItemStack stack = mc.player.containerMenu.getCarried();
              mc.player.containerMenu.setCarried(ItemStack.EMPTY);

              if (parentGui instanceof CuriosScreen) {
                mc.player.clientSideCloseContainer();
                mc.gui.setScreen(new InventoryScreen(mc.player));
                mc.player.inventoryMenu.setCarried(stack);
                ClientPlayNetworking.send(new CPacketOpenVanilla(stack));
              } else {
                ClientPlayNetworking.send(new CPacketOpenCurios(stack));
              }
            }
          });
    this.parentGui = parentGui;
  }

  @Override
  public void extractContents(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY,
                              float partialTicks) {
    Pair<Integer, Integer> offsets =
        CuriosScreen.getButtonOffset(parentGui instanceof CreativeModeInventoryScreen);
    this.setX(top.theillusivec4.curios.client.ClientScreenAccessBridge.left(parentGui) + offsets.getFirst() + 2);
    int yOffset = parentGui instanceof CreativeModeInventoryScreen ? 70 : 85;
    this.setY(top.theillusivec4.curios.client.ClientScreenAccessBridge.top(parentGui) + offsets.getSecond() + yOffset);

    if (parentGui instanceof CreativeModeInventoryScreen gui) {
      boolean isInventoryTab = gui.isInventoryOpen();
      this.active = isInventoryTab;

      if (!isInventoryTab) {
        return;
      }
    }
    super.extractContents(guiGraphics, mouseX, mouseY, partialTicks);
  }
}
