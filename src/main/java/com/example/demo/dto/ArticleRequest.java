package com.example.demo.dto;

import com.example.demo.entity.Visibility;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ArticleRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String content,
        @NotNull Visibility visibility) {
}