package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.Comment;

public record CommentResponse(
        Long id,
        Long articleId,
        String content,
        LocalDateTime createdAt,
        String authorUsername,
        String authorFullName) {

    public static CommentResponse from(Comment c) {
        return new CommentResponse(
                c.getId(),
                c.getArticle().getId(),
                c.getContent(),
                c.getCreatedAt(),
                c.getAuthor().getUsername(),
                c.getAuthor().getFullName());
    }
}