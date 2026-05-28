package com.yahabibi.domain.restaurant;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ConsensusCalculator {

    private static final Map<String, String> DIMENSION_LABELS = Map.of(
        "alcohol_policy", "禁酒饮",
        "smoking_policy", "禁烟",
        "private_room", "有包厢",
        "business_dining", "适合商务接待",
        "family_dining", "适合家庭聚餐"
    );

    public List<Consensus> compute(List<TagEvidence> evidences) {
        if (evidences == null || evidences.isEmpty()) {
            return List.of();
        }

        Map<String, List<TagEvidence>> byDimension = evidences.stream()
            .collect(Collectors.groupingBy(TagEvidence::getDimension));

        List<Consensus> result = new ArrayList<>();
        for (Map.Entry<String, List<TagEvidence>> entry : byDimension.entrySet()) {
            String dimension = entry.getKey();
            List<TagEvidence> votes = entry.getValue();
            long yesCount = votes.stream().filter(vote -> "yes".equals(vote.getValue())).count();
            double confidence = (double) yesCount / votes.size();
            String label = DIMENSION_LABELS.getOrDefault(dimension, dimension);
            result.add(new Consensus(dimension, label, confidence, Consensus.computeState(confidence)));
        }
        return result;
    }
}
