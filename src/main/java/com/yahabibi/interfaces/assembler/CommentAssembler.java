package com.yahabibi.interfaces.assembler;

import com.yahabibi.domain.content.Comment;
import com.yahabibi.domain.user.User;
import com.yahabibi.interfaces.vo.CommentVO;

public final class CommentAssembler {

    private CommentAssembler() {
    }

    public static CommentVO toVO(Comment comment, User author) {
        if (comment == null) {
            return null;
        }
        return new CommentVO(
            comment.getId(),
            comment.getPostId(),
            comment.getAuthorId(),
            comment.getContent(),
            comment.getCreatedAt(),
            UserAssembler.toVO(author)
        );
    }
}
