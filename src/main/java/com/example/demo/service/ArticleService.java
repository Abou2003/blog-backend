package com.example.demo.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.ArticleRequest;
import com.example.demo.dto.ArticleResponse;
import com.example.demo.entity.Article;
import com.example.demo.entity.User;
import com.example.demo.entity.Visibility;
import com.example.demo.repository.ArticleRepository;
import com.example.demo.repository.FriendshipRepository;
import com.example.demo.repository.UserRepository;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final FriendshipRepository friendshipRepository;

    public ArticleService(ArticleRepository articleRepository,
                          UserRepository userRepository,
                          FriendshipRepository friendshipRepository) {
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
    }

    @Transactional
    public ArticleResponse create(String username, ArticleRequest req) {
        Article article = new Article();
        article.setTitle(req.title());
        article.setContent(req.content());
        article.setVisibility(req.visibility());
        article.setAuthor(findUser(username));
        return ArticleResponse.from(articleRepository.save(article));
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> mine(String username) {
        User user = findUser(username);
        return articleRepository.findByAuthorIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(ArticleResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> feed(String username) {
        User user = findUser(username);
        return articleRepository.findFeed(user.getId())
                .stream()
                .map(ArticleResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ArticleResponse get(Long id, String username) {
        return ArticleResponse.from(findReadable(id, username));
    }

    /** Renvoie l'article si l'utilisateur peut le lire, sinon 404 (on ne révèle pas son existence). */
    @Transactional(readOnly = true)
    public Article findReadable(Long id, String username) {
        Article article = findArticle(id);
        if (!canRead(article, username)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Article introuvable");
        }
        return article;
    }

    @Transactional
    public ArticleResponse update(Long id, String username, ArticleRequest req) {
        Article article = findArticle(id);
        checkAuthor(article, username);
        article.setTitle(req.title());
        article.setContent(req.content());
        article.setVisibility(req.visibility());
        return ArticleResponse.from(articleRepository.save(article));
    }

    @Transactional
    public void delete(Long id, String username) {
        Article article = findArticle(id);
        checkAuthor(article, username);
        articleRepository.delete(article);
    }

    // ---------- utilitaires ----------

    private boolean canRead(Article article, String username) {
        if (isAuthor(article, username)) {
            return true;
        }
        if (article.getVisibility() != Visibility.PUBLIC) {
            return false;
        }
        User viewer = findUser(username);
        return friendshipRepository.existsByUserIdAndFriendId(viewer.getId(), article.getAuthor().getId());
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur inconnu"));
    }

    private Article findArticle(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article introuvable"));
    }

    private boolean isAuthor(Article article, String username) {
        return article.getAuthor().getUsername().equals(username);
    }

    private void checkAuthor(Article article, String username) {
        if (!isAuthor(article, username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous n'êtes pas l'auteur de cet article");
        }
    }
}