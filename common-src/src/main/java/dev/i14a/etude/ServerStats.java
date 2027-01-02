package dev.i14a.etude;

import java.util.ArrayDeque;
import java.util.Deque;

public final class ServerStats {
    private record Sample(long gameTime, long realMillis) {
    }

    private static final Deque<Sample> SAMPLES = new ArrayDeque<>();
    private static final long WINDOW_MS = 30_000;
    private static final long PREFERRED_WINDOW_MS = 10_000;
    private static final long MIN_SPAN_MS = 1_500;
    private static final long PAUSED_SPAN_MS = 3_000;
    private static final long STALE_MS = 15_000;

    private ServerStats() {
    }

    public static synchronized void onTimePacket(long gameTime) {
        onTimePacket(gameTime, System.currentTimeMillis());
    }

    static synchronized void onTimePacket(long gameTime, long now) {
        Sample prev = SAMPLES.peekLast();
        if (prev != null && (gameTime < prev.gameTime() || now - prev.realMillis() > WINDOW_MS)) {
            // World/dimension change or a long gap: old samples no longer
            // describe the current server tick rate.
            SAMPLES.clear();
        }
        SAMPLES.addLast(new Sample(gameTime, now));
        while (SAMPLES.size() > 2 && now - SAMPLES.peekFirst().realMillis() > WINDOW_MS) {
            SAMPLES.removeFirst();
        }
    }

    public static synchronized double tps() {
        return tps(System.currentTimeMillis());
    }

    static synchronized double tps(long now) {
        if (SAMPLES.size() < 2) {
            return -1;
        }
        Sample last = SAMPLES.peekLast();
        if (now - last.realMillis() > STALE_MS) {
            return -1;
        }
        // Paused: samples covering several seconds all carry the same
        // game time (singleplayer pause feeds this every second).
        Sample first = SAMPLES.peekFirst();
        long sameSince = last.realMillis();
        var descending = SAMPLES.descendingIterator();
        while (descending.hasNext()) {
            Sample sample = descending.next();
            if (sample.gameTime() != last.gameTime()) {
                break;
            }
            sameSince = sample.realMillis();
        }
        if (last.realMillis() - sameSince >= PAUSED_SPAN_MS) {
            return -2;
        }
        // Prefer a ~10s window, but fall back to the full sample span so
        // servers that send time packets sparsely still produce a value
        // instead of a permanent "-".
        Sample start = first;
        for (Sample sample : SAMPLES) {
            if (last.realMillis() - sample.realMillis() <= PREFERRED_WINDOW_MS) {
                start = sample;
                break;
            }
        }
        if (last.realMillis() - start.realMillis() < MIN_SPAN_MS) {
            start = first;
        }
        long tickDelta = last.gameTime() - start.gameTime();
        long realDelta = last.realMillis() - start.realMillis();
        if (tickDelta <= 0 || realDelta < MIN_SPAN_MS) {
            return -1;
        }
        return Math.min(20.0, tickDelta * 1000.0 / realDelta);
    }

    static synchronized void clear() {
        SAMPLES.clear();
    }

    public static double mspt() {
        double tps = tps();
        return tps <= 0 ? -1 : 1000.0 / tps;
    }
}
