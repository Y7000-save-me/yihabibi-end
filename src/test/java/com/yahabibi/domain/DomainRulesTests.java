package com.yahabibi.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yahabibi.domain.content.Post;
import com.yahabibi.domain.restaurant.Consensus;
import com.yahabibi.domain.restaurant.ConsensusCalculator;
import com.yahabibi.domain.restaurant.GeoLocation;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.restaurant.TagEvidence;
import com.yahabibi.domain.shared.valueobject.AuditStatus;
import com.yahabibi.domain.user.ExpLevel;
import com.yahabibi.domain.user.User;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class DomainRulesTests {

    @Test
    void expLevelFollowsConfiguredThresholds() {
        assertThat(ExpLevel.calculate(0)).isEqualTo(1);
        assertThat(ExpLevel.calculate(10)).isEqualTo(2);
        assertThat(ExpLevel.calculate(70)).isEqualTo(4);
        assertThat(ExpLevel.calculate(1200)).isEqualTo(8);
    }

    @Test
    void userGainExpRecomputesLevel() {
        User user = User.createWechatUser("openid-001");

        user.gainExp(30);

        assertThat(user.getExp()).isEqualTo(30);
        assertThat(user.getLevel()).isEqualTo(3);
    }

    @Test
    void restaurantCanOnlyReviewFromPendingStatus() {
        Restaurant restaurant = Restaurant.create(
            "Demo Restaurant",
            "Zhejiang",
            "Hangzhou",
            "Xihu",
            "No. 1 Road",
            new GeoLocation(new BigDecimal("30.2723510"), new BigDecimal("120.1305920")),
            1L
        );

        restaurant.approve();

        assertThat(restaurant.getStatus()).isEqualTo(AuditStatus.APPROVED);
        assertThatThrownBy(restaurant::reject).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void postHotScoreUsesLikesCommentsAndAge() {
        Post post = Post.restore(
            1L,
            1L,
            List.of(),
            2L,
            "review",
            "A reliable place",
            "The food and service were both solid.",
            List.of(),
            "",
            "",
            List.of(),
            List.of(),
            10,
            5,
            0,
            false,
            false,
            AuditStatus.APPROVED,
            LocalDateTime.now().minusHours(12),
            LocalDateTime.now().minusHours(12)
        );

        post.refreshHotScore();

        assertThat(post.getHotScore()).isEqualTo(33);
    }

    @Test
    void geoLocationCalculatesDistanceInMeters() {
        GeoLocation westLake = new GeoLocation(new BigDecimal("30.2443810"), new BigDecimal("120.1500000"));
        GeoLocation eastStation = new GeoLocation(new BigDecimal("30.2913050"), new BigDecimal("120.2120100"));

        assertThat(westLake.distanceTo(eastStation)).isBetween(7000, 9000);
    }

    @Test
    void consensusCalculatorGroupsVotesByDimension() {
        ConsensusCalculator calculator = new ConsensusCalculator();
        List<TagEvidence> evidences = List.of(
            TagEvidence.create(1L, 1L, "alcohol_policy", "yes"),
            TagEvidence.create(1L, 2L, "alcohol_policy", "yes"),
            TagEvidence.create(1L, 3L, "alcohol_policy", "yes"),
            TagEvidence.create(1L, 4L, "alcohol_policy", "no")
        );

        List<Consensus> result = calculator.compute(evidences);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).dimension()).isEqualTo("alcohol_policy");
        assertThat(result.get(0).confidence()).isEqualTo(0.75);
        assertThat(result.get(0).state()).isEqualTo("社区高共识");
    }
}
