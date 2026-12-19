package armoredroar.fabric;

import armoredroar.Platform;
import armoredroar.client.RoarClient;
import armoredroar.client.RoarOverlay;
import armoredroar.net.RoarEffectPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class ArmoredRoarFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        RoarClient.ROAR_KEY = KeyBindingHelper.registerKeyBinding(RoarClient.createKey());
        ClientTickEvents.END_CLIENT_TICK.register(RoarClient::clientTick);
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> RoarOverlay.render(graphics));

        ClientPlayNetworking.registerGlobalReceiver(RoarEffectPayload.TYPE,
                (payload, context) -> RoarClient.onEffect(payload));

        Platform.CLIENT = payload -> ClientPlayNetworking.send(payload);
    }
}
