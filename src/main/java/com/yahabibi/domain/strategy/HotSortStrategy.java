package com.yahabibi.domain.strategy;

import com.yahabibi.domain.content.Post;
import java.util.Comparator;
import java.util.List;

public class HotSortStrategy implements SortStrategy<Post> {

    @Override
    public String name() {
        return "hot";
    }

    @Override
    public List<Post> sort(List<Post> items, Object context) {
        return items.stream()
            .sorted(Comparator.comparingInt(Post::getHotScore).reversed()
                .thenComparing(Post::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
            .toList();
    }
}
