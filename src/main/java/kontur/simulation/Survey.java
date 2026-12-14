package kontur.simulation;

/** Adjacent field sources are sampled once per second. */
public final class Survey {
    public static final int COMPLETE = 11, LOST = 12;
    public static boolean running(int phase) { return phase > 0 && phase < COMPLETE; }
    public static int start(int phase, boolean signal) {
        if (running(phase)) return phase;
        return signal ? 1 : LOST;
    }
    public static int advance(int phase, boolean signal) {
        if (!running(phase)) return phase;
        return signal ? phase + 1 : LOST;
    }
}
