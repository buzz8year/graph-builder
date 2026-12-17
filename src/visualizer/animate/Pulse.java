package visualizer.animate;


import javax.swing.Timer;

/**
 * NOTE: Reusable oscillation engine: a phase advanced on a fixed-interval Swing timer
 * (by a per-shape step) that exposes the sine of that phase and the 0.5..1
 * "breathing" value used for hover/selection pulses. The timer callback repaints
 * the owning shape; both Vertex and Edge drive one, and hover + selection share
 * the same Pulse so they don't each spin their own timer. When nothing animates,
 * the timer stops and the phase resets so the idle shape is fully opaque.
 */
public final class Pulse
{
    // NOTE: frame interval, tunable via -Dpulse.ms (smaller is smoother, repaints more).
    public static final int FRAME_MS = (int) (long) Long.getLong("pulse.ms", 33L);
    // NOTE: stop accumulating the phase past this to avoid float drift.
    public static final double RESET_AT = 1e6;

    private double phase = 0.0;
    private final float step;
    private final Runnable onFrame;
    private Timer timer;

    public Pulse(Runnable onFrame, float step)
    {
        this.onFrame = onFrame;
        this.step = step;
    }

    public boolean isActive()
    {
        return timer != null && timer.isRunning();
    }

    public void start()
    {
        if (timer != null && timer.isRunning())
            return;

        if (timer == null)
            timer = new Timer(FRAME_MS, _ -> {
                phase += step;
                if (phase > RESET_AT)
                    phase = 0.0;
                onFrame.run();
            });

        timer.start();
    }

    public void stop()
    {
        if (timer != null) { timer.stop(); timer = null; }
    }

    public void reset()
    {
        phase = 0.0;
    }

    // NOTE: raw phase (radians), its sine, and the 0.5..1 breathing value.
    public double phase() { return phase; }
    public double sin()   { return Math.sin(phase); }
    public double value() { return 0.5 + 0.5 * Math.sin(phase); }

    // NOTE: amplitude gate — 0 when the shape isn't animating, else the breathing value.
    public double amp(boolean active)
    {
        return active ? value() : 0.0;
    }
}
