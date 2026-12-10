package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.Article;
import com.example.demo.entity.Visibility;

public record ArticleResponse(
        Long id,
        String title,
        String content,
        Visibility visibility,
        LocalDateTime createdAt,
        String authorUsername,
        String authorFullName) {

    public static ArticleResponse from(Article a) {
        return new ArticleResponse(
                a.getId(),
                a.getTitle(),
                a.getContent(),
                a.getVisibility(),
                a.getCreatedAt(),
                a.getAuthor().getUsername(),
                a.getAuthor().getFullName());
    }
}