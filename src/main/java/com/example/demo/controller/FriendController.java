package com.example.demo.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.UserSummary;
import com.example.demo.service.FriendService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/friends")
@Tag(name = "Amis")
public class FriendController {

    private final FriendService friendService;

    public FriendController(FriendService friendService) {
        this.friendService = friendService;
    }

    @PostMapping("/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public UserSummary add(@PathVariable Long userId, Principal principal) {
        return friendService.add(principal.getName(), userId);
    }

    @GetMapping
    public List<UserSummary> list(Principal principal) {
        return friendService.list(principal.getName());
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long userId, Principal principal) {
        friendService.remove(principal.getName(), userId);
    }
}