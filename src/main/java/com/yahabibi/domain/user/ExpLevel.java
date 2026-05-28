package com.yahabibi.domain.user;

public final class ExpLevel {

    private static final int[] THRESHOLDS = {0, 10, 30, 70, 150, 300, 600, 1200};

    private ExpLevel() {
    }

    public static int calculate(int exp) {
        if (exp < 0) {
            throw new IllegalArgumentException("Experience cannot be negative");
        }
        for (int i = THRESHOLDS.length - 1; i >= 0; i--) {
            if (exp >= THRESHOLDS[i]) {
                return i + 1;
            }
        }
        return 1;
    }
}
