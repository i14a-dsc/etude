package dev.i14a.etude;

import java.util.ArrayDeque;
import java.util.Deque;

public final class ServerStats {
    private record Sample(long gameTime, long realMillis) {
    }

    private static final Deque<Sample> SAMPLES = new ArrayDeque<>();

    private ServerStats() {
    }

    public static synchronized void onTimePacket(long gameTime) {
        long now = System.currentTimeMillis();
        SAMPLES.addLast(new Sample(gameTime, now));
        while (SAMPLES.size() > 2 && now - SAMPLES.peekFirst().realMillis() > 10000) {
            SAMPLES.removeFirst();
        }
    }

    public static synchronized double tps() {
        if (SAMPLES.size() < 2) {
            return -1;
        }
        Sample first = SAMPLES.peekFirst();
        Sample last = SAMPLES.peekLast();
        long tickDelta = last.gameTime() - first.gameTime();
        long realDelta = last.realMillis() - first.realMillis();
        if (tickDelta <= 0 || realDelta <= 0) {
            return -1;
        }
        return Math.min(20.0, tickDelta * 1000.0 / realDelta);
    }

    public static double mspt() {
        double tps = tps();
        return tps <= 0 ? -1 : 1000.0 / tps;
    }
}
