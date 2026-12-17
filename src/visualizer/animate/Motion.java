package visualizer.animate;


import java.awt.Color;

/**
 * NOTE:
 * Pure animation math used while painting: how a pulsing shape modulates its own
 * color — hover brightness, depth desaturation, and the glow pulse factor. These
 * are stateless primitives (no timers/fields); shapes compose them. The tunable
 * ranges keep the original -D keys/defaults so behavior is unchanged.
 */
public final class Motion
{
    private Motion() {}

    // NOTE: hover brightness range (multiplier on the assigned color), tunable via
    // -Dhover.b.min / -Dhover.b.max.
    public static final double HOVER_B_MIN = Double.parseDouble(System.getProperty("hover.b.min", "0.9"));
    public static final double HOVER_B_MAX = Double.parseDouble(System.getProperty("hover.b.max", "2.0"));

    // NOTE: depth desaturation floor — far shapes never lose more saturation than this
    // (0.25 = drop to a quarter), tunable via -Dsat.floor.
    public static final double SAT_FLOOR = Double.parseDouble(System.getProperty("sat.floor", "0.25"));

    // NOTE: glow ring intensity — larger is a wider halo, tunable via -Dglow.
    public static final int GLOW = Integer.getInteger("glow", 45);

    // NOTE: brightness multiplier for the hover pulse at a given amplitude.
    public static double brightness(double amp)
    {
        return HOVER_B_MIN + (HOVER_B_MAX - HOVER_B_MIN) * amp;
    }

    // NOTE: scale a color's RGB by B, clamped to [0,255] per channel.
    public static Color brighten(Color c, double B)
    {
        return new Color(
                Math.clamp((int) (c.getRed()   * B), 0, 255),
                Math.clamp((int) (c.getGreen() * B), 0, 255),
                Math.clamp((int) (c.getBlue()  * B), 0, 255));
    }

    // NOTE: desaturate a color by depthFade toward SAT_FLOOR (far vertices fade toward
    // the background but keep enough saturation to stay legible).
    public static Color desaturate(Color c, double depthFade)
    {
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        hsb[1] = (float) Math.max(SAT_FLOOR, hsb[1] * (SAT_FLOOR + (1.0 - SAT_FLOOR) * depthFade));

        return Color.getHSBColor(hsb[0], hsb[1], hsb[2]);
    }

    // NOTE: glow pulse factor — a brighter hover pulse vs a gentler non-hover one.
    public static double glowPulseFactor(boolean hover, double amp, double glowBoost)
    {
        return hover
                ? (0.5 + amp * 1.5)
                : (1 + amp * glowBoost);
    }
}
