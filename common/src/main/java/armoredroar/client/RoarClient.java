package armoredroar.client;

import armoredroar.ArmoredRoar;
import armoredroar.ArmoredRoarSounds;
import armoredroar.Platform;
import armoredroar.RoarConfig;
import armoredroar.net.RoarEffectPayload;
import armoredroar.net.RoarRequestPayload;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.lwjgl.glfw.GLFW;
import software.bernie.geckolib.animation.AnimationProcessor;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

/** Everything the client does for the roar: key, jaw animation, camera shake, overlay state. */
public final class RoarClient {
    public static KeyMapping ROAR_KEY;

    private static final class JawState {
        final long startNanos;
        final float duration;
        JawState(long startNanos, float duration) { this.startNanos = startNanos; this.duration = duration; }
    }

    private static final Map<Integer, JawState> JAW = new HashMap<>();

    private static long effectStartNanos = 0L;
    private static float effectDuration = 0.0f;
    private static float effectIntensity = 0.0f;

    private RoarClient() {}

    public static KeyMapping createKey() {
        return new KeyMapping("key.armoredroar.roar", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.armoredroar");
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0.0f, 1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    // ---------------------------------------------------------------- input + network
    public static void clientTick(Minecraft mc) {
        if (ROAR_KEY != null) {
            while (ROAR_KEY.consumeClick()) {
                if (mc.player == null) continue;
                if (!ArmoredRoar.isArmoredTitan(mc.player.getVehicle())) {
                    mc.player.displayClientMessage(Component.translatable("message.armoredroar.not_titan"), true);
                } else if (Platform.CLIENT != null) {
                    Platform.CLIENT.send(new RoarRequestPayload());
                }
            }
        }
        if (!JAW.isEmpty()) {
            long now = System.nanoTime();
            Iterator<Map.Entry<Integer, JawState>> it = JAW.entrySet().iterator();
            while (it.hasNext()) {
                JawState s = it.next().getValue();
                if ((now - s.startNanos) / 1.0e9f > s.duration + 1.0f) it.remove();
            }
        }
    }

    public static void onEffect(RoarEffectPayload p) {
        long now = System.nanoTime();
        float duration = p.durationTicks() / 20.0f;
        JAW.put(p.titanId(), new JawState(now, duration));
        if (p.intensity() > 0.0f) {
            effectStartNanos = now;
            effectDuration = duration;
            effectIntensity = Mth.clamp(p.intensity(), 0.0f, 1.0f);
            if (RoarConfig.painSound()) {
                float volume = Mth.clamp(0.25f + effectIntensity * 0.75f, 0.0f, 1.0f);
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ArmoredRoarSounds.ROAR_NOISE, 1.0f, volume));
            }
        }
    }

    // ---------------------------------------------------------------- jaw (called from GeoModelMixin)
    private static float jawOpenness(float t, float duration) {
        if (t < 0.0f || t > duration + 0.4f) return 0.0f;
        float opening = smooth(t / 0.35f);
        float closing = 1.0f - smooth((t - (duration - 0.6f)) / 0.6f);
        float tremble = 1.0f - 0.10f * (0.5f + 0.5f * (float) Math.sin(t * 19.0f));
        return Math.min(opening, closing) * tremble;
    }

    public static void applyJaw(GeoModel<?> model, Object animatable) {
        if (JAW.isEmpty() || !(animatable instanceof Entity entity)) return;
        JawState state = JAW.get(entity.getId());
        if (state == null) return;
        float open = jawOpenness((System.nanoTime() - state.startNanos) / 1.0e9f, state.duration);
        if (open <= 0.0f) return;

        AnimationProcessor<?> processor = model.getAnimationProcessor();
        GeoBone jaw = processor.getBone("mouth");
        if (jaw != null) {
            jaw.setRotX(jaw.getRotX() + open * (float) Math.toRadians(RoarConfig.jawOpenDegrees()));
        }
        GeoBone head = processor.getBone("head");
        if (head != null) {
            head.setRotX(head.getRotX() - open * (float) Math.toRadians(RoarConfig.headTiltDegrees()));
        }
    }

    // ---------------------------------------------------------------- discomfort effects
    public static float effectElapsed() {
        return (System.nanoTime() - effectStartNanos) / 1.0e9f;
    }

    /** 0..1, already multiplied by the distance based intensity. */
    public static float effectEnvelope() {
        if (effectIntensity <= 0.0f) return 0.0f;
        float t = effectElapsed();
        if (t < 0.0f || t > effectDuration) {
            effectIntensity = 0.0f;
            return 0.0f;
        }
        float in = smooth(t / 0.4f);
        float out = smooth((effectDuration - t) / 2.5f);
        return effectIntensity * Math.min(in, out);
    }

    /** {yawDegrees, pitchDegrees} to add to the camera, or null when there is nothing to do. */
    public static float[] cameraOffset() {
        if (!RoarConfig.screenShake()) return null;
        float env = effectEnvelope();
        if (env <= 0.001f) return null;
        float t = effectElapsed();
        float s = RoarConfig.shakeStrength() * env;
        float yaw = s * (1.9f * (float) Math.sin(t * 2.1f) + 0.7f * (float) Math.sin(t * 7.3f + 1.3f) + 0.35f * (float) Math.sin(t * 23.0f));
        float pitch = s * (1.5f * (float) Math.sin(t * 1.7f + 2.0f) + 0.6f * (float) Math.sin(t * 8.9f) + 0.30f * (float) Math.sin(t * 27.0f + 0.5f));
        return new float[] {yaw, pitch};
    }
}
