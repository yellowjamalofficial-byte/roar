package armoredroar.net;

import armoredroar.ArmoredRoar;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server -> client: a titan started to roar.
 * titanId: entity id of the roaring titan (client opens its jaw);
 * intensity: 0 = just watch/hear it (the shifter himself), >0 = suffer from it (1 = very close).
 */
public record RoarEffectPayload(int titanId, int durationTicks, float intensity) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RoarEffectPayload> TYPE =
            new CustomPacketPayload.Type<>(ArmoredRoar.id("roar_effect"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RoarEffectPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RoarEffectPayload::titanId,
            ByteBufCodecs.VAR_INT, RoarEffectPayload::durationTicks,
            ByteBufCodecs.FLOAT, RoarEffectPayload::intensity,
            RoarEffectPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
