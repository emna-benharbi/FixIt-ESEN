package tn.esen.fixit.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class LoginAttemptLimiter {

    private static final int MAX = 5;
    private static final long FENETRE_MS = 15 * 60 * 1000L;
    private static final Map<String, long[]> ESSAIS = new ConcurrentHashMap<>();

    private LoginAttemptLimiter() {}

    public static boolean isBlocked(String cle) {
        long[] a = ESSAIS.get(cle);
        if (a == null) return false;
        if (System.currentTimeMillis() - a[1] > FENETRE_MS) {
            ESSAIS.remove(cle);
            return false;
        }
        return a[0] >= MAX;
    }

    public static void recordFailure(String cle) {
        long now = System.currentTimeMillis();
        ESSAIS.compute(cle, (k, a) -> {
            if (a == null || now - a[1] > FENETRE_MS) return new long[]{1, now};
            a[0]++;
            return a;
        });
    }

    public static void reset(String cle) {
        ESSAIS.remove(cle);
    }
}