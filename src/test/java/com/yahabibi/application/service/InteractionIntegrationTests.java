package com.yahabibi.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.yahabibi.application.dto.command.CreateCommentCommand;
import com.yahabibi.application.dto.command.CreatePostCommand;
import com.yahabibi.application.dto.command.SubmitTagEvidenceCommand;
import com.yahabibi.domain.account.AccountDeletionRepository;
import com.yahabibi.domain.content.Post;
import com.yahabibi.domain.content.PostRepository;
import com.yahabibi.domain.favorite.FavoriteRepository;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.restaurant.TagEvidenceRepository;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.infrastructure.auth.UserContext;
import com.yahabibi.interfaces.vo.AuthLoginVO;
import com.yahabibi.interfaces.vo.CreatePostVO;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
@TestPropertySource(properties = "wechat.mock-enabled=true")
class InteractionIntegrationTests {

    @Autowired
    private AuthAppService authAppService;
    @Autowired
    private AccountAppService accountAppService;
    @Autowired
    private PostAppService postAppService;
    @Autowired
    private FavoriteAppService favoriteAppService;
    @Autowired
    private RestaurantAppService restaurantAppService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RestaurantRepository restaurantRepository;
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private FavoriteRepository favoriteRepository;
    @Autowired
    private TagEvidenceRepository tagEvidenceRepository;
    @Autowired
    private AccountDeletionRepository accountDeletionRepository;

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void likeFavoriteCommentAndTagEvidenceUseRealRepositories() {
        User author = createUser("author");
        User voter = createUser("voter");
        Restaurant restaurant = createApprovedRestaurant(author.getId());

        UserContext.set(author.getId());
        CreatePostVO createdPost = postAppService.create(new CreatePostCommand(
            restaurant.getId(),
            "review",
            "Integration title",
            "Integration summary",
            List.of(),
            List.of("family"),
            List.of("noodle")
        ));
        UserContext.clear();

        UserContext.set(voter.getId());
        assertThat(postAppService.toggleLike(createdPost.postId()).liked()).isTrue();
        assertThat(postRepository.findById(createdPost.postId()).orElseThrow().getLikes()).isEqualTo(1);
        assertThat(postAppService.toggleLike(createdPost.postId()).liked()).isFalse();
        assertThat(postRepository.findById(createdPost.postId()).orElseThrow().getLikes()).isZero();

        assertThat(favoriteAppService.toggle(restaurant.getId()).isFav()).isTrue();
        assertThat(favoriteRepository.existsByUserIdAndRestaurantId(voter.getId(), restaurant.getId())).isTrue();
        assertThat(favoriteAppService.toggle(restaurant.getId()).isFav()).isFalse();
        assertThat(favoriteRepository.existsByUserIdAndRestaurantId(voter.getId(), restaurant.getId())).isFalse();

        postAppService.comment(createdPost.postId(), new CreateCommentCommand("This is useful."));
        Post commented = postRepository.findById(createdPost.postId()).orElseThrow();
        assertThat(commented.getCommentCount()).isEqualTo(1);

        assertThat(restaurantAppService.submitTagEvidence(
            restaurant.getId(), new SubmitTagEvidenceCommand("private_room", "yes")).updated()).isFalse();
        assertThat(restaurantAppService.submitTagEvidence(
            restaurant.getId(), new SubmitTagEvidenceCommand("private_room", "no")).updated()).isTrue();
        assertThat(tagEvidenceRepository.findByRestaurantId(restaurant.getId())).hasSize(1);
        assertThat(restaurantRepository.findById(restaurant.getId()).orElseThrow().getConsensus())
            .singleElement()
            .satisfies(consensus -> {
                assertThat(consensus.dimension()).isEqualTo("private_room");
                assertThat(consensus.confidence()).isZero();
            });
    }

    @Test
    void reloginCancelsPendingAccountDeletion() {
        String code = "cancel-" + UUID.randomUUID();
        AuthLoginVO login = authAppService.login(code);

        UserContext.set(login.userId());
        assertThat(accountAppService.requestDeletion().alreadyPending()).isFalse();
        assertThat(accountDeletionRepository.findPendingByUserId(login.userId())).isPresent();
        assertThat(userRepository.findById(login.userId()).orElseThrow().hasPendingDeletion()).isTrue();
        UserContext.clear();

        authAppService.login(code);

        assertThat(accountDeletionRepository.findPendingByUserId(login.userId())).isEmpty();
        assertThat(userRepository.findById(login.userId()).orElseThrow().hasPendingDeletion()).isFalse();
    }

    private User createUser(String label) {
        return userRepository.save(User.createWechatUser("test-" + label + "-" + UUID.randomUUID()));
    }

    private Restaurant createApprovedRestaurant(Long submittedBy) {
        Restaurant restaurant = Restaurant.create(
            "Integration Restaurant " + UUID.randomUUID(),
            "Zhejiang",
            "Hangzhou",
            "Xihu",
            "No.1 Test Road",
            null,
            submittedBy
        );
        restaurant.approve();
        return restaurantRepository.save(restaurant);
    }
}
