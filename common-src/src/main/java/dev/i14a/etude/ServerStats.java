package dev.i14a.etude;

import java.util.ArrayDeque;
import java.util.Deque;

public final class ServerStats {
    private record Sample(long gameTime, long realMillis) {
    }

    private static final Deque<Sample> SAMPLES = new ArrayDeque<>();
    private static boolean paused;

    private ServerStats() {
    }

    public static synchronized void onTimePacket(long gameTime) {
        long now = System.currentTimeMillis();
        Sample prev = SAMPLES.peekLast();
        if (prev != null && gameTime > prev.gameTime() && (paused || now - prev.realMillis() > 2500)) {
            SAMPLES.clear();
            paused = false;
        } else if (prev != null && gameTime == prev.gameTime()) {
            paused = true;
        }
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
        long now = System.currentTimeMillis();
        if (now - last.realMillis() > 2500) {
            return -2;
        }
        var it = SAMPLES.descendingIterator();
        while (it.hasNext()) {
            Sample s = it.next();
            if (now - s.realMillis() >= 2000) {
                if (s.gameTime() == last.gameTime()) {
                    return -2;
                }
                break;
            }
        }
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
