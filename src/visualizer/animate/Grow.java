package visualizer.animate;


import javax.swing.Timer;

/**
 * NOTE: One-shot linear ramp (0 -> 1) over DURATION_MS on its own Swing timer, used for
 * the edge grow-in (a freshly created edge draws from the source endpoint toward
 * the target). The callback repaints the owner; the ramp self-stops at 1.
 * value() == 1 means settled (no grow). Tunables keep the original -D keys/defaults.
 */
public final class Grow
{
    public static final long  DURATION_MS = Long.getLong("edge.grow.ms", 500L);
    public static final long  FRAME_MS    = Long.getLong("edge.grow.frame.ms", 16L);
    public static final float PULSE_AMP   = Float.parseFloat(System.getProperty("edge.grow.pulse", "0.35"));

    // NOTE: 1 == settled
    private float value = 1f;
    private final Runnable onFrame;
    private Timer timer;

    public Grow(Runnable onFrame)
    {
        this.onFrame = onFrame;
    }

    public boolean active() { return value < 1f; }
    public float value()    { return value; }

    public void start()
    {
        if (timer != null)
            timer.stop();

        value = 0f;
        timer = new Timer((int) FRAME_MS, _ -> {
            value += (float) FRAME_MS / (float) DURATION_MS;
            if (value >= 1f) { value = 1f; stop(); }
            onFrame.run();
        });

        timer.setRepeats(true);
        timer.start();
    }

    public void stop()
    {
        if (timer != null) { timer.stop(); timer = null; }
    }

    // NOTE: jump straight to settled (used when the edge is removed or a run starts).
    public void settle()
    {
        stop();
        value = 1f;
    }
}
