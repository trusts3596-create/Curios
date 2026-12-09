package top.theillusivec4.curios.common.network.client;

import org.jetbrains.annotations.NotNull;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import top.theillusivec4.curios.CuriosConstants;

public record CPacketRequestSync() implements CustomPacketPayload {

  public static final Type<CPacketRequestSync> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath(CuriosConstants.MOD_ID, "request_sync"));
  public static final StreamCodec<RegistryFriendlyByteBuf, CPacketRequestSync> STREAM_CODEC =
      StreamCodec.of((buf, payload) -> {
      }, buf -> new CPacketRequestSync());

  @NotNull
  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
