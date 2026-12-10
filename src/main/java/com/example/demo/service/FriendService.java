package com.example.demo.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.UserSummary;
import com.example.demo.entity.Friendship;
import com.example.demo.entity.User;
import com.example.demo.repository.FriendshipRepository;
import com.example.demo.repository.UserRepository;

@Service
public class FriendService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;

    public FriendService(FriendshipRepository friendshipRepository, UserRepository userRepository) {
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserSummary> search(String currentUsername, String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return userRepository.findTop20ByUsernameContainingIgnoreCase(query.trim())
                .stream()
                .filter(u -> !u.getUsername().equals(currentUsername))
                .map(UserSummary::from)
                .toList();
    }

    @Transactional
    public UserSummary add(String currentUsername, Long friendId) {
        User me = findUser(currentUsername);
        User friend = userRepository.findById(friendId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        if (me.getId().equals(friend.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Vous ne pouvez pas vous ajouter vous-même");
        }
        if (friendshipRepository.existsByUserIdAndFriendId(me.getId(), friend.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet utilisateur est déjà dans vos amis");
        }

        friendshipRepository.save(new Friendship(me, friend));
        return UserSummary.from(friend);
    }

    @Transactional(readOnly = true)
    public List<UserSummary> list(String currentUsername) {
        User me = findUser(currentUsername);
        return friendshipRepository.findByUserIdOrderByCreatedAtDesc(me.getId())
                .stream()
                .map(f -> UserSummary.from(f.getFriend()))
                .toList();
    }

    @Transactional
    public void remove(String currentUsername, Long friendId) {
        User me = findUser(currentUsername);
        Friendship friendship = friendshipRepository.findByUserIdAndFriendId(me.getId(), friendId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ami introuvable"));
        friendshipRepository.delete(friendship);
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur inconnu"));
    }
}