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

package top.theillusivec4.curios.config;

import com.google.gson.JsonObject;

public class CuriosClientConfig {

  public static final Client CLIENT = new Client();

  public static void load() {
    JsonObject json = JsonConfig.load("curios-client.json");
    CLIENT.renderCurios.set(!json.has("renderCurios") || json.get("renderCurios").getAsBoolean());
    CLIENT.enableButton.set(!json.has("enableButton") || json.get("enableButton").getAsBoolean());
    CLIENT.buttonXOffset.set(json.has("buttonXOffset") ? json.get("buttonXOffset").getAsInt() : 0);
    CLIENT.buttonYOffset.set(json.has("buttonYOffset") ? json.get("buttonYOffset").getAsInt() : 0);
    CLIENT.creativeButtonXOffset.set(
        json.has("creativeButtonXOffset") ? json.get("creativeButtonXOffset").getAsInt() : 0);
    CLIENT.creativeButtonYOffset.set(
        json.has("creativeButtonYOffset") ? json.get("creativeButtonYOffset").getAsInt() : 0);
    CLIENT.buttonCorner.set(Client.ButtonCorner.TOP_LEFT);

    if (json.has("buttonCorner")) {

      try {
        CLIENT.buttonCorner.set(
            Client.ButtonCorner.valueOf(json.get("buttonCorner").getAsString().toUpperCase(
                java.util.Locale.ROOT)));
      } catch (IllegalArgumentException ignored) {
      }
    }
    JsonObject defaults = new JsonObject();
    defaults.addProperty("renderCurios", CLIENT.renderCurios.get());
    defaults.addProperty("enableButton", CLIENT.enableButton.get());
    defaults.addProperty("buttonXOffset", CLIENT.buttonXOffset.get());
    defaults.addProperty("buttonYOffset", CLIENT.buttonYOffset.get());
    defaults.addProperty("creativeButtonXOffset", CLIENT.creativeButtonXOffset.get());
    defaults.addProperty("creativeButtonYOffset", CLIENT.creativeButtonYOffset.get());
    defaults.addProperty("buttonCorner", CLIENT.buttonCorner.get().name());
    JsonConfig.save("curios-client.json", defaults);
  }

  public static class Client {

    public final ConfigValue<Boolean> renderCurios = new ConfigValue<>(true);
    public final ConfigValue<Boolean> enableButton = new ConfigValue<>(true);
    public final ConfigValue<Integer> buttonXOffset = new ConfigValue<>(0);
    public final ConfigValue<Integer> buttonYOffset = new ConfigValue<>(0);
    public final ConfigValue<Integer> creativeButtonXOffset = new ConfigValue<>(0);
    public final ConfigValue<Integer> creativeButtonYOffset = new ConfigValue<>(0);
    public final ConfigValue<ButtonCorner> buttonCorner = new ConfigValue<>(ButtonCorner.TOP_LEFT);

    public enum ButtonCorner {
      TOP_LEFT(26, -75, 73, -62), TOP_RIGHT(61, -75, 95, -62), BOTTOM_LEFT(26, -20, 73,
          -29), BOTTOM_RIGHT(61, -20, 95, -29);
      final int xoffset;
      final int yoffset;
      final int creativeXoffset;
      final int creativeYoffset;

      ButtonCorner(int x, int y, int creativeX, int creativeY) {
        xoffset = x;
        yoffset = y;
        creativeXoffset = creativeX;
        creativeYoffset = creativeY;
      }

      public int getXoffset() {
        return xoffset;
      }

      public int getYoffset() {
        return yoffset;
      }

      public int getCreativeXoffset() {
        return creativeXoffset;
      }

      public int getCreativeYoffset() {
        return creativeYoffset;
      }
    }
  }
}
