package com.yahabibi.infrastructure.persistence.converter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.yahabibi.domain.content.Comment;
import com.yahabibi.domain.content.Post;
import com.yahabibi.domain.shared.valueobject.AuditStatus;
import com.yahabibi.infrastructure.persistence.dataobject.PostCommentDO;
import com.yahabibi.infrastructure.persistence.dataobject.PostDO;
import java.util.List;

public class PostConverter {

    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {
    };
    private static final TypeReference<List<Long>> LONG_LIST = new TypeReference<>() {
    };

    public Post toDomain(PostDO dataObject) {
        if (dataObject == null) {
            return null;
        }
        return Post.restore(
            dataObject.getId(),
            dataObject.getRestaurantId(),
            JsonFieldConverter.readList(dataObject.getRelatedRestaurantIds(), LONG_LIST),
            dataObject.getAuthorId(),
            dataObject.getType(),
            dataObject.getTitle(),
            dataObject.getSummary(),
            JsonFieldConverter.readList(dataObject.getImages(), STRING_LIST),
            dataObject.getCover(),
            dataObject.getCoverAlt(),
            JsonFieldConverter.readList(dataObject.getTags(), STRING_LIST),
            JsonFieldConverter.readList(dataObject.getDishes(), STRING_LIST),
            intValue(dataObject.getLikes()),
            intValue(dataObject.getCommentCount()),
            intValue(dataObject.getHotScore()),
            flag(dataObject.getPinned()),
            flag(dataObject.getRecommended()),
            AuditStatus.fromValue(dataObject.getStatus()),
            dataObject.getCreatedAt(),
            dataObject.getUpdatedAt()
        );
    }

    public PostDO toDataObject(Post post) {
        if (post == null) {
            return null;
        }
        PostDO dataObject = new PostDO();
        dataObject.setId(post.getId());
        dataObject.setRestaurantId(post.getRestaurantId());
        dataObject.setAuthorId(post.getAuthorId());
        dataObject.setType(post.getType());
        dataObject.setTitle(post.getTitle());
        dataObject.setSummary(post.getSummary());
        dataObject.setImages(JsonFieldConverter.writeList(post.getImages()));
        dataObject.setCover(post.getCover());
        dataObject.setCoverAlt(post.getCoverAlt());
        dataObject.setTags(JsonFieldConverter.writeList(post.getTags()));
        dataObject.setDishes(JsonFieldConverter.writeList(post.getDishes()));
        dataObject.setRelatedRestaurantIds(JsonFieldConverter.writeList(post.getRelatedRestaurantIds()));
        dataObject.setLikes(post.getLikes());
        dataObject.setCommentCount(post.getCommentCount());
        dataObject.setHotScore(post.getHotScore());
        dataObject.setPinned(post.isPinned() ? 1 : 0);
        dataObject.setRecommended(post.isRecommended() ? 1 : 0);
        dataObject.setStatus(post.getStatus().value());
        dataObject.setCreatedAt(post.getCreatedAt());
        dataObject.setUpdatedAt(post.getUpdatedAt());
        return dataObject;
    }

    public Comment toDomain(PostCommentDO dataObject) {
        if (dataObject == null) {
            return null;
        }
        return Comment.restore(
            dataObject.getId(),
            dataObject.getPostId(),
            dataObject.getAuthorId(),
            dataObject.getContent(),
            AuditStatus.fromValue(dataObject.getStatus()),
            dataObject.getCreatedAt()
        );
    }

    public PostCommentDO toDataObject(Comment comment) {
        if (comment == null) {
            return null;
        }
        PostCommentDO dataObject = new PostCommentDO();
        dataObject.setId(comment.getId());
        dataObject.setPostId(comment.getPostId());
        dataObject.setAuthorId(comment.getAuthorId());
        dataObject.setContent(comment.getContent());
        dataObject.setStatus(comment.getStatus().value());
        dataObject.setCreatedAt(comment.getCreatedAt());
        return dataObject;
    }

    private static boolean flag(Integer value) {
        return value != null && value == 1;
    }

    private static int intValue(Integer value) {
        return value == null ? 0 : value;
    }
}
