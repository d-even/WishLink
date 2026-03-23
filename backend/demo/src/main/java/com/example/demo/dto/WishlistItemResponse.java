package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishlistItemResponse {
    private Long id;
    private String productName;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String imageUrl;
    private String productUrl;
    private String platform;
    private BigDecimal rating;
    private String availability;
    private LocalDateTime addedAt;
}
