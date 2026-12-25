package dev.i14a.etude;

public final class CombatStats {
    private static double reach = -1;
    private static int combo;
    private static long lastHitAt;

    private CombatStats() {
    }

    public static void onHit(double distance) {
        long now = System.currentTimeMillis();
        combo = now - lastHitAt < 2000 ? combo + 1 : 1;
        lastHitAt = now;
        reach = distance;
    }

    public static String line() {
        if (reach < 0 || System.currentTimeMillis() - lastHitAt > 5000) {
            return "Reach: -  Combo: 0";
        }
        return String.format("Reach: %.2f  Combo: %d", reach, combo);
    }
}
