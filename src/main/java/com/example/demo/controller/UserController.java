package com.example.demo.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.UserSummary;
import com.example.demo.service.FriendService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Utilisateurs")
public class UserController {

    private final FriendService friendService;

    public UserController(FriendService friendService) {
        this.friendService = friendService;
    }

    @GetMapping("/search")
    public List<UserSummary> search(@RequestParam String username, Principal principal) {
        return friendService.search(principal.getName(), username);
    }
}