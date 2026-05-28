package com.yahabibi.infrastructure.task;

import com.yahabibi.domain.restaurant.ConsensusCalculator;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.restaurant.TagEvidenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConsensusComputeTask {

    private final RestaurantRepository restaurantRepository;
    private final TagEvidenceRepository tagEvidenceRepository;
    private final ConsensusCalculator consensusCalculator = new ConsensusCalculator();

    @Scheduled(cron = "0 0 4 * * ?")
    @Transactional
    public void computeAllConsensus() {
        int count = 0;
        for (Long restaurantId : tagEvidenceRepository.findRestaurantIdsWithEvidence(1000)) {
            restaurantRepository.findById(restaurantId).ifPresent(restaurant -> {
                restaurant.updateConsensus(consensusCalculator.compute(
                    tagEvidenceRepository.findByRestaurantId(restaurantId)
                ));
                restaurantRepository.update(restaurant);
            });
            count++;
        }
        log.info("Consensus compute completed, restaurants={}", count);
    }
}
