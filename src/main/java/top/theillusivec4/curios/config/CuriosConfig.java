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

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

/**
 * JSON based replacement for NeoForge's ModConfigSpec. The public field names mirror upstream so
 * code paths and third-party integrations keep working.
 */
public class CuriosConfig {

  public static final Common COMMON = new Common();
  public static final Server SERVER = new Server();

  public static void load() {
    JsonObject commonJson = JsonConfig.load("curios-common.json");
    COMMON.slots.clear();

    if (commonJson.has("slots") && commonJson.get("slots").isJsonArray()) {

      for (var element : commonJson.getAsJsonArray("slots")) {

        if (element.isJsonPrimitive()) {
          COMMON.slots.add(element.getAsString());
        }
      }
    }
    JsonObject serverJson = JsonConfig.load("curios-server.json");
    SERVER.keepCurios.set(KeepCurios.DEFAULT);

    if (serverJson.has("keepCurios")) {

      try {
        SERVER.keepCurios.set(KeepCurios.valueOf(
            serverJson.get("keepCurios").getAsString().toUpperCase(java.util.Locale.ROOT)));
      } catch (IllegalArgumentException ignored) {
      }
    }
    SERVER.minimumColumns.set(serverJson.has("minimumColumns")
                                  ? serverJson.get("minimumColumns").getAsInt() : 1);
    SERVER.maxSlotsPerPage.set(serverJson.has("maxSlotsPerPage")
                                   ? serverJson.get("maxSlotsPerPage").getAsInt() : 48);

    JsonObject defaults = new JsonObject();
    JsonArray slotsArray = new JsonArray();

    for (String slot : COMMON.slots) {
      slotsArray.add(slot);
    }
    defaults.add("slots", slotsArray);
    JsonConfig.save("curios-common.json", defaults);
    JsonObject serverDefaults = new JsonObject();
    serverDefaults.addProperty("keepCurios", SERVER.keepCurios.get().name());
    serverDefaults.addProperty("minimumColumns", SERVER.minimumColumns.get());
    serverDefaults.addProperty("maxSlotsPerPage", SERVER.maxSlotsPerPage.get());
    JsonConfig.save("curios-server.json", serverDefaults);
  }

  public static class Common {

    public List<String> slots = new ArrayList<>();
  }

  public static class Server {

    public final ConfigValue<KeepCurios> keepCurios = new ConfigValue<>(KeepCurios.DEFAULT);
    public final ConfigValue<Integer> minimumColumns = new ConfigValue<>(1);
    public final ConfigValue<Integer> maxSlotsPerPage = new ConfigValue<>(48);
  }

  public enum KeepCurios {
    ON,
    DEFAULT,
    OFF
  }
}
