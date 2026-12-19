package armoredroar.neoforge;

import armoredroar.ArmoredRoar;
import armoredroar.Platform;
import armoredroar.client.RoarClient;
import armoredroar.client.RoarOverlay;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = ArmoredRoar.MOD_ID, dist = Dist.CLIENT)
public class ArmoredRoarNeoForgeClient {
    public ArmoredRoarNeoForgeClient(IEventBus modEventBus) {
        RoarClient.ROAR_KEY = RoarClient.createKey();
        modEventBus.addListener(this::registerKeys);
        modEventBus.addListener(this::registerGuiLayers);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        Platform.CLIENT = payload -> PacketDistributor.sendToServer(payload);
    }

    private void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(RoarClient.ROAR_KEY);
    }

    private void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ArmoredRoar.id("roar_overlay"), (graphics, deltaTracker) -> RoarOverlay.render(graphics));
    }

    private void onClientTick(ClientTickEvent.Post event) {
        RoarClient.clientTick(Minecraft.getInstance());
    }
}
