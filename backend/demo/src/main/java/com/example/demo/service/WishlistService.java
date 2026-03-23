package com.example.demo.service;

import com.example.demo.dto.WishlistItemResponse;
import com.example.demo.model.User;
import com.example.demo.model.WishlistItem;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WishlistItemRepository;
import com.example.demo.scraper.ScrapedProduct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistItemRepository wishlistItemRepository;
    private final UserRepository userRepository;
    private final ScraperService scraperService;

    public WishlistItemResponse addItem(String email, String url) throws Exception {
        User user = getUser(email);

        if (wishlistItemRepository.existsByProductUrlAndUserId(url, user.getId())) {
            throw new RuntimeException("Product already in wishlist");
        }

        ScrapedProduct product = scraperService.scrape(url);

        WishlistItem item = WishlistItem.builder()
                .user(user)
                .productName(product.getProductName())
                .price(product.getPrice())
                .originalPrice(product.getOriginalPrice())
                .imageUrl(product.getImageUrl())
                .productUrl(product.getProductUrl())
                .platform(product.getPlatform())
                .rating(product.getRating())
                .availability(product.getAvailability())
                .build();

        WishlistItem saved = wishlistItemRepository.save(item);
        return toResponse(saved);
    }

    public List<WishlistItemResponse> getAll(String email) {
        User user = getUser(email);
        return wishlistItemRepository.findByUserIdOrderByAddedAtDesc(user.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public void deleteItem(String email, Long itemId) {
        User user = getUser(email);
        WishlistItem item = wishlistItemRepository.findByIdAndUserId(itemId, user.getId())
                .orElseThrow(() -> new RuntimeException("Item not found"));
        wishlistItemRepository.delete(item);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    private WishlistItemResponse toResponse(WishlistItem item) {
        return WishlistItemResponse.builder()
                .id(item.getId())
                .productName(item.getProductName())
                .price(item.getPrice())
                .originalPrice(item.getOriginalPrice())
                .imageUrl(item.getImageUrl())
                .productUrl(item.getProductUrl())
                .platform(item.getPlatform())
                .rating(item.getRating())
                .availability(item.getAvailability())
                .addedAt(item.getAddedAt())
                .build();
    }
}
