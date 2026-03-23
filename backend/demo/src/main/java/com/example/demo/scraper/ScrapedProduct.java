package com.example.demo.scraper;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ScrapedProduct {
    private String productName;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String imageUrl;
    private String productUrl;
    private String platform;
    private BigDecimal rating;
    private String availability;
}
