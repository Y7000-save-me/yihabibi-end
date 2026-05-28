package com.yahabibi.domain.strategy;

import com.yahabibi.domain.content.Post;
import java.util.Comparator;
import java.util.List;

public class LatestSortStrategy implements SortStrategy<Post> {

    @Override
    public String name() {
        return "latest";
    }

    @Override
    public List<Post> sort(List<Post> items, Object context) {
        return items.stream()
            .sorted(Comparator.comparing(Post::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
            .toList();
    }
}
