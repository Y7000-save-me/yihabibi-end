package com.yahabibi.domain.strategy;

import java.util.List;

public interface SortStrategy<T> {

    String name();

    List<T> sort(List<T> items, Object context);
}
