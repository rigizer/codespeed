package com.d208.cs.common.repository.question;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 게시물 ID별 개수 */
public record IdCount(int id, long count) {
    public static Map<Integer, Integer> toMap(List<IdCount> counts) {
        return counts.stream().collect(Collectors.toMap(IdCount::id, c -> (int) c.count()));
    }
}
