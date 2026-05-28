package com.yahabibi.infrastructure.seed;

public record SeedResult(
    int apiCalls,
    int rawPois,
    int filteredOut,
    int duplicated,
    int inserted
) {
}
