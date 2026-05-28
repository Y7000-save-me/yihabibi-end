package com.yahabibi.application.listener;

import com.yahabibi.domain.content.Post;
import com.yahabibi.domain.content.PostRepository;
import com.yahabibi.domain.restaurant.ConsensusCalculator;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.restaurant.TagEvidenceRepository;
import com.yahabibi.domain.shared.event.CommentCreatedEvent;
import com.yahabibi.domain.shared.event.PostLikedEvent;
import com.yahabibi.domain.shared.event.PostPublishedEvent;
import com.yahabibi.domain.shared.event.TagEvidenceSubmittedEvent;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class InteractionSideEffectListener {

    private final RestaurantRepository restaurantRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final TagEvidenceRepository tagEvidenceRepository;
    private final ConsensusCalculator consensusCalculator = new ConsensusCalculator();

    @EventListener
    @Transactional
    public void onPostPublished(PostPublishedEvent event) {
        restaurantRepository.findById(event.getRestaurantId()).ifPresent(restaurant -> {
            restaurant.incrementHotDiscussions();
            restaurantRepository.update(restaurant);
        });
        userRepository.findById(event.getAuthorId()).ifPresent(user -> {
            user.gainExp(3);
            userRepository.update(user);
        });
    }

    @EventListener
    @Transactional
    public void onCommentCreated(CommentCreatedEvent event) {
        postRepository.findById(event.getPostId()).ifPresent(post -> {
            post.addComment();
            post.refreshHotScore();
            postRepository.update(post);
        });
        userRepository.findById(event.getAuthorId()).ifPresent(user -> {
            user.gainExp(1);
            userRepository.update(user);
        });
    }

    @EventListener
    @Transactional
    public void onPostLiked(PostLikedEvent event) {
        postRepository.findById(event.getPostId()).ifPresent(post -> updatePostLikeCount(post, event.isLiked()));
        if (event.isLiked()) {
            userRepository.findById(event.getPostAuthorId()).ifPresent(user -> {
                user.receiveLike();
                userRepository.update(user);
            });
        }
    }

    @EventListener
    @Transactional
    public void onTagEvidenceSubmitted(TagEvidenceSubmittedEvent event) {
        restaurantRepository.findById(event.getRestaurantId()).ifPresent(restaurant -> {
            restaurant.updateConsensus(consensusCalculator.compute(
                tagEvidenceRepository.findByRestaurantId(event.getRestaurantId())
            ));
            restaurantRepository.update(restaurant);
        });
    }

    private void updatePostLikeCount(Post post, boolean liked) {
        if (liked) {
            post.receiveLike();
        } else {
            post.removeLike();
        }
        post.refreshHotScore();
        postRepository.update(post);
    }
}
