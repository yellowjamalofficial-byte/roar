package armoredroar.client;

import armoredroar.RoarConfig;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;

/** Darkening + faint pixel noise around the edges of the screen. */
public final class RoarOverlay {
    private static final Random RNG = new Random();

    private RoarOverlay() {}

    private static int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }

    public static void render(GuiGraphics g) {
        float env = RoarClient.effectEnvelope();
        if (env <= 0.001f) return;
        int w = g.guiWidth();
        int h = g.guiHeight();
        float t = RoarClient.effectElapsed();

        if (RoarConfig.darkening()) {
            float pulse = 0.88f + 0.12f * (float) Math.sin(t * 4.7f);
            int a = clamp255((int) (255.0f * 0.42f * env * pulse));
            g.fill(0, 0, w, h, a << 24);
            int edge = clamp255((int) (255.0f * 0.55f * env));
            g.fillGradient(0, 0, w, h / 3, edge << 24, 0);
            g.fillGradient(0, h - h / 3, w, h, 0, edge << 24);
        }

        if (RoarConfig.pixelNoise()) {
            int count = (int) (520 * env);
            float band = 0.18f;
            for (int n = 0; n < count; n++) {
                int x;
                int y;
                if (RNG.nextFloat() < 0.75f) {
                    if (RNG.nextBoolean()) {
                        x = RNG.nextInt(w);
                        y = RNG.nextBoolean() ? (int) (RNG.nextFloat() * h * band) : h - 1 - (int) (RNG.nextFloat() * h * band);
                    } else {
                        y = RNG.nextInt(h);
                        x = RNG.nextBoolean() ? (int) (RNG.nextFloat() * w * band) : w - 1 - (int) (RNG.nextFloat() * w * band);
                    }
                } else {
                    x = RNG.nextInt(w);
                    y = RNG.nextInt(h);
                }
                int size = 1 + RNG.nextInt(3);
                int v = RNG.nextBoolean() ? 255 : RNG.nextInt(90);
                int alpha = clamp255((int) ((18 + RNG.nextInt(46)) * env));
                g.fill(x, y, x + size, y + size, (alpha << 24) | (v << 16) | (v << 8) | v);
            }
        }
    }
}
