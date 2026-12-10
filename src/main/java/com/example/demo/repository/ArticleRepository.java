package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Article;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    List<Article> findByAuthorIdOrderByCreatedAtDesc(Long authorId);

    @Query("""
            select a from Article a join fetch a.author
            where a.author.id = :userId
               or (a.visibility = com.example.demo.entity.Visibility.PUBLIC
                   and a.author.id in (select f.friend.id from Friendship f where f.user.id = :userId))
            order by a.createdAt desc
            """)
    List<Article> findFeed(@Param("userId") Long userId);
}