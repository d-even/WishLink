package com.example.demo.controller;

import com.example.demo.dto.ScrapeRequest;
import com.example.demo.dto.WishlistItemResponse;
import com.example.demo.service.WishlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping
    public ResponseEntity<WishlistItemResponse> addItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ScrapeRequest request) throws Exception {
        WishlistItemResponse item = wishlistService.addItem(userDetails.getUsername(), request.getUrl());
        return ResponseEntity.ok(item);
    }

    @GetMapping
    public ResponseEntity<List<WishlistItemResponse>> getAll(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(wishlistService.getAll(userDetails.getUsername()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        wishlistService.deleteItem(userDetails.getUsername(), id);
        return ResponseEntity.noContent().build();
    }
}
