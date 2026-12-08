package top.theillusivec4.curios.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class JsonConfig {

  private static final Logger LOG = LoggerFactory.getLogger("Curios Config");
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  static JsonObject load(String fileName) {
    Path path = FabricLoader.getInstance().getConfigDir().resolve(fileName);

    if (Files.exists(path)) {

      try {
        String contents = Files.readString(path, StandardCharsets.UTF_8);
        JsonObject object = GSON.fromJson(contents, JsonObject.class);

        if (object != null) {
          return object;
        }
      } catch (Exception e) {
        LOG.warn("Failed to read {}: {}", fileName, e.toString());
      }
    }
    return new JsonObject();
  }

  static void save(String fileName, JsonObject object) {
    Path path = FabricLoader.getInstance().getConfigDir().resolve(fileName);

    try {
      Files.createDirectories(path.getParent());
      Files.writeString(path, GSON.toJson(object), StandardCharsets.UTF_8);
    } catch (IOException e) {
      LOG.warn("Failed to write {}: {}", fileName, e.toString());
    }
  }

  private JsonConfig() {
  }
}
