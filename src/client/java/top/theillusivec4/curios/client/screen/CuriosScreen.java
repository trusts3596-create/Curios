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

package top.theillusivec4.curios.client.screen;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.function.Predicate;
import org.jetbrains.annotations.NotNull;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import top.theillusivec4.curios.CuriosConstants;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.client.ICuriosScreen;
import top.theillusivec4.curios.client.CuriosKeyMappings;
import top.theillusivec4.curios.client.screen.button.CosmeticButton;
import top.theillusivec4.curios.client.screen.button.CuriosButton;
import top.theillusivec4.curios.client.screen.button.ICuriosWidget;
import top.theillusivec4.curios.client.screen.button.PageButton;
import top.theillusivec4.curios.client.screen.button.RenderButton;
import top.theillusivec4.curios.common.inventory.CurioSlot;
import top.theillusivec4.curios.common.inventory.container.CuriosMenu;
import top.theillusivec4.curios.common.network.client.CPacketPage;
import top.theillusivec4.curios.common.network.client.CPacketToggleRender;
import top.theillusivec4.curios.config.CuriosClientConfig;

public class CuriosScreen extends AbstractContainerScreen<CuriosMenu> implements ICuriosScreen {

  static final Identifier CURIO_INVENTORY =
      Identifier.fromNamespaceAndPath(
          CuriosConstants.MOD_ID, "textures/gui/curios/inventory.png");

  private static int scrollCooldown = 0;

  public int panelWidth = 0;

  public CuriosScreen(CuriosMenu curiosMenu, Inventory playerInventory, Component title) {
    super(curiosMenu, playerInventory, title);
    this.titleLabelX = 97;
  }

  public static Pair<Integer, Integer> getButtonOffset(boolean isCreative) {
    CuriosClientConfig.Client client = CuriosClientConfig.CLIENT;
    CuriosClientConfig.Client.ButtonCorner corner = client.buttonCorner.get();
    int x = 0;
    int y = 0;

    if (isCreative) {
      x += corner.getCreativeXoffset() + client.creativeButtonXOffset.get();
      y += corner.getCreativeYoffset() + client.creativeButtonYOffset.get();
    } else {
      x += corner.getXoffset() + client.buttonXOffset.get();
      y += corner.getYoffset() + client.buttonYOffset.get();
    }
    return new Pair<>(x, y);
  }

  @Override
  public void init() {
    super.init();
    this.panelWidth = this.menu.panelWidth;
    Pair<Integer, Integer> offsets = getButtonOffset(false);
    CuriosButton buttonCurios =
        new CuriosButton(
            this,
            this.leftPos + offsets.getFirst() - 2,
            this.height / 2 + offsets.getSecond() - 2,
            10,
            10,
            CuriosButton.BIG);

    if (CuriosClientConfig.CLIENT.enableButton.get()) {
      this.addRenderableWidget(buttonCurios);
    }
    this.updateRenderButtons();
  }

  private final List<Renderable> curioWidgets = new java.util.ArrayList<>();
  private final List<RenderButton> renderButtons = new java.util.ArrayList<>();

  public int getLeftPosPublic() {
    return this.leftPos;
  }

  public int getTopPosPublic() {
    return this.topPos;
  }

  public void updateRenderButtons() {

    for (Renderable widget : this.curioWidgets) {

      if (widget instanceof GuiEventListener listener) {
        this.removeWidget(listener);
      }
    }
    this.curioWidgets.clear();
    this.renderButtons.clear();
    this.panelWidth = this.menu.panelWidth;

    if (this.menu.hasCosmetics) {
      CosmeticButton cosmeticButton =
          new CosmeticButton(this, this.leftPos + 17, this.topPos - 18, 20, 17);
      this.addRenderableWidget(cosmeticButton);
      this.curioWidgets.add(cosmeticButton);
    }

    if (this.menu.totalPages > 1) {
      PageButton next =
          new PageButton(this, this.leftPos + 17, this.topPos + 2, 11, 12, PageButton.Type.NEXT);
      PageButton prev =
          new PageButton(this, this.leftPos + 17, this.topPos + 2, 11, 12,
                         PageButton.Type.PREVIOUS);
      this.addRenderableWidget(next);
      this.addRenderableWidget(prev);
      this.curioWidgets.add(next);
      this.curioWidgets.add(prev);
    }

    for (Slot inventorySlot : this.menu.slots) {

      if (inventorySlot instanceof CurioSlot curioSlot && curioSlot.canToggleRender()) {
        RenderButton renderButton =
            new RenderButton(
                curioSlot,
                this.leftPos + inventorySlot.x + 12,
                this.topPos + inventorySlot.y - 1,
                8,
                8,
                75,
                0,
                CURIO_INVENTORY,
                (button) ->
                    ClientPlayNetworking.send(
                        new CPacketToggleRender(
                            curioSlot.getId(), curioSlot.getSlotIndex())));
        this.addRenderableWidget(renderButton);
        this.curioWidgets.add(renderButton);
        this.renderButtons.add(renderButton);
      }
    }
  }

  @Override
  public void extractRenderState(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY,
                                 float partialTicks) {
    this.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
    super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);

    for (RenderButton renderButton : this.renderButtons) {
      renderButton.renderButtonOverlay(guiGraphics, mouseX, mouseY, partialTicks);
    }
    this.extractTooltip(guiGraphics, mouseX, mouseY);
  }

  @Override
  protected void extractLabels(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
    guiGraphics.text(this.font, this.title, 97, 6, -12566464, false);
  }

  @Override
  public void extractBackground(
      @NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
    int i = this.leftPos;
    int j = this.topPos;
    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, INVENTORY_LOCATION, i, j, 0, 0, 176,
                     this.imageHeight, 256, 256);

    if (this.minecraft != null && this.minecraft.player != null) {
      InventoryScreen.extractEntityInInventoryFollowsMouse(
          guiGraphics,
          i + 26,
          j + 8,
          i + 75,
          j + 78,
          30,
          0.0625F,
          mouseX,
          mouseY,
          this.minecraft.player);
    }

    if (this.menu.totalPages > 1) {
      scrollCooldown = Math.max(0, scrollCooldown - 1);
    }

    if (this.minecraft == null || this.minecraft.player == null) {
      return;
    }
    CuriosApi.getCuriosInventory(this.minecraft.player)
        .ifPresent(
            handler -> {
              int xOffset = -33;
              int yOffset = j;
              boolean pageOffset = this.menu.totalPages > 1;

              if (this.menu.hasCosmetics) {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, CURIO_INVENTORY, i + xOffset + 2,
                                 yOffset - 23, 32, 0, 28, 24, 256, 256);
              }
              List<Integer> grid = this.menu.grid;
              xOffset -= (grid.size() - 1) * 18;

              for (int r = 0; r < grid.size(); r++) {
                int rows = grid.get(r);
                int upperHeight = 7 + rows * 18;
                int xTexOffset = 91;

                if (pageOffset) {
                  upperHeight += 8;
                }

                if (r != 0) {
                  xTexOffset += 7;
                }
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, CURIO_INVENTORY, i + xOffset,
                                 yOffset,
                                 xTexOffset, 0, 25, upperHeight, 256, 256);
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, CURIO_INVENTORY, i + xOffset,
                                 yOffset + upperHeight, xTexOffset, 159, 25, 7, 256, 256);

                if (grid.size() == 1) {
                  xTexOffset += 7;
                  guiGraphics.blit(RenderPipelines.GUI_TEXTURED, CURIO_INVENTORY, i + xOffset + 7,
                                   yOffset, xTexOffset, 0, 25, upperHeight, 256, 256);
                  guiGraphics.blit(RenderPipelines.GUI_TEXTURED, CURIO_INVENTORY, i + xOffset + 7,
                                   yOffset + upperHeight, xTexOffset, 159, 25, 7, 256, 256);
                }

                if (r == 0) {
                  xOffset += 25;
                } else {
                  xOffset += 18;
                }
              }
              xOffset -= (grid.size()) * 18;

              if (pageOffset) {
                yOffset += 8;
              }

              for (int rows : grid) {
                int upperHeight = rows * 18;
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, CURIO_INVENTORY, i + xOffset,
                                 yOffset + 7, 7, 7, 18, upperHeight, 256, 256);
                xOffset += 18;
              }

              for (Slot slot : this.menu.slots) {

                if (slot instanceof CurioSlot curioSlot && curioSlot.isCosmetic()) {
                  guiGraphics.blit(RenderPipelines.GUI_TEXTURED, CURIO_INVENTORY,
                                   slot.x + this.leftPos - 1, slot.y + this.topPos - 1,
                                   32, 50, 18, 18, 256, 256);
                }
              }
            });
  }

  @Override
  public boolean keyPressed(@NotNull KeyEvent event) {

    if (super.keyPressed(event)) {
      return true;
    } else if (KeyMappingHelper.isActiveAndMatches(CuriosKeyMappings.OPEN_CURIOS_INVENTORY,
                                                   event)) {
      LocalPlayer playerEntity = this.minecraft != null ? this.minecraft.player : null;

      if (playerEntity != null) {
        playerEntity.closeContainer();
      }
      return true;
    }
    return false;
  }

  @Override
  public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {

    if (this.menu.totalPages > 1
        && mouseX < this.leftPos
        && mouseX > this.leftPos - this.panelWidth
        && mouseY > this.topPos
        && mouseY < this.topPos + this.imageHeight
        && scrollCooldown <= 0) {
      ClientPlayNetworking.send(
          new CPacketPage(this.getMenu().containerId, scrollY == -1));
      scrollCooldown = 2;
    }
    return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
  }
}
