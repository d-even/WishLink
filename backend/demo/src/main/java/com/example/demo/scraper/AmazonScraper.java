package com.example.demo.scraper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AmazonScraper {

    public ScrapedProduct scrape(String url) throws Exception {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept-Language", "en-US,en;q=0.9")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8")
                .timeout(15000)
                .get();

        // Product name
        String name = getText(doc, "#productTitle");

        // Price - try multiple selectors
        String priceText = getText(doc, ".a-price .a-offscreen");
        if (priceText.isEmpty()) priceText = getText(doc, "#priceblock_ourprice");
        if (priceText.isEmpty()) priceText = getText(doc, "#priceblock_dealprice");
        if (priceText.isEmpty()) priceText = getText(doc, ".a-price-whole");

        // Original/MRP price
        String originalPriceText = getText(doc, ".a-text-price .a-offscreen");

        // Image
        String imageUrl = getAttr(doc, "#landingImage", "src");
        if (imageUrl.isEmpty()) imageUrl = getAttr(doc, "#imgBlkFront", "src");

        // Rating
        String ratingText = getAttr(doc, "[data-hook='rating-out-of-text']", "aria-label");
        if (ratingText.isEmpty()) ratingText = getText(doc, ".a-icon-alt");

        // Availability
        String availability = getText(doc, "#availability span");
        if (availability.isEmpty()) availability = "In Stock";

        return ScrapedProduct.builder()
                .productName(name.trim())
                .price(parsePrice(priceText))
                .originalPrice(parsePrice(originalPriceText))
                .imageUrl(imageUrl)
                .productUrl(url)
                .platform("AMAZON")
                .rating(parseRating(ratingText))
                .availability(availability.trim())
                .build();
    }

    private String getText(Document doc, String selector) {
        Element el = doc.selectFirst(selector);
        return el != null ? el.text() : "";
    }

    private String getAttr(Document doc, String selector, String attr) {
        Element el = doc.selectFirst(selector);
        return el != null ? el.attr(attr) : "";
    }

    private BigDecimal parsePrice(String text) {
        if (text == null || text.isEmpty()) return null;
        String cleaned = text.replaceAll("[^0-9.]", "").trim();
        if (cleaned.isEmpty()) return null;
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal parseRating(String text) {
        if (text == null || text.isEmpty()) return null;
        try {
            String cleaned = text.split(" ")[0].trim();
            return new BigDecimal(cleaned);
        } catch (Exception e) {
            return null;
        }
    }
}
