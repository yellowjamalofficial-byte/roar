package armoredroar.fabric;

import armoredroar.Platform;
import armoredroar.RoarServer;
import armoredroar.net.RoarEffectPayload;
import armoredroar.net.RoarRequestPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class ArmoredRoarFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(RoarRequestPayload.TYPE, RoarRequestPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(RoarEffectPayload.TYPE, RoarEffectPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(RoarRequestPayload.TYPE,
                (payload, context) -> RoarServer.handleRequest(context.player()));

        Platform.SERVER = (player, payload) -> {
            if (ServerPlayNetworking.canSend(player, payload.type())) {
                ServerPlayNetworking.send(player, payload);
            }
        };
    }
}
