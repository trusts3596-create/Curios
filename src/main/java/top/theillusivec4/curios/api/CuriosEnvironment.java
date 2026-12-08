package top.theillusivec4.curios.api;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Environment helper replacing NeoForge's {@code FMLLoader.getDist()}.
 */
public final class CuriosEnvironment {

  public static boolean isClient() {
    return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
  }

  private CuriosEnvironment() {
  }
}
