package com.yahabibi.domain.restaurant;

public record Consensus(String dimension, String label, double confidence, String state) {

    public Consensus {
        if (dimension == null || dimension.isBlank()) {
            throw new IllegalArgumentException("Consensus dimension cannot be blank");
        }
        if (confidence < 0 || confidence > 1) {
            throw new IllegalArgumentException("Consensus confidence must be between 0 and 1");
        }
        state = state == null || state.isBlank() ? computeState(confidence) : state;
    }

    public static String computeState(double confidence) {
        if (confidence >= 0.8) {
            return "高共识";
        }
        if (confidence >= 0.6) {
            return "社区高共识";
        }
        return "待确认";
    }
}
