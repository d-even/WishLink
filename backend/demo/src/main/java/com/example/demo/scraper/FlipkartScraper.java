package com.example.demo.scraper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class FlipkartScraper {

    public ScrapedProduct scrape(String url) throws Exception {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept-Language", "en-US,en;q=0.9")
                .timeout(15000)
                .get();

        // Product name - Flipkart uses span.B_NuCI or h1.yhB1nd
        String name = getText(doc, "span.B_NuCI");
        if (name.isEmpty()) name = getText(doc, "h1.yhB1nd");
        if (name.isEmpty()) name = getText(doc, "h1._9E25nV");

        // Current price
        String priceText = getText(doc, "div._30jeq3");
        if (priceText.isEmpty()) priceText = getText(doc, "div._1_WHN1");

        // Original price (strikethrough)
        String originalPriceText = getText(doc, "div._3I9_wc");
        if (originalPriceText.isEmpty()) originalPriceText = getText(doc, "div._27UcVY");

        // Image
        String imageUrl = getAttr(doc, "img._396cs4", "src");
        if (imageUrl.isEmpty()) imageUrl = getAttr(doc, "img._2r_T1I", "src");
        if (imageUrl.isEmpty()) imageUrl = getAttr(doc, "div._3kidJX img", "src");

        // Rating
        String ratingText = getText(doc, "div._3LWZlK");

        // Availability
        String availability = "In Stock";
        Element outOfStock = doc.selectFirst("div._16FRp0");
        if (outOfStock != null) availability = "Out of Stock";

        return ScrapedProduct.builder()
                .productName(name.trim())
                .price(parsePrice(priceText))
                .originalPrice(parsePrice(originalPriceText))
                .imageUrl(imageUrl)
                .productUrl(url)
                .platform("FLIPKART")
                .rating(parseRating(ratingText))
                .availability(availability)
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
            return new BigDecimal(text.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
