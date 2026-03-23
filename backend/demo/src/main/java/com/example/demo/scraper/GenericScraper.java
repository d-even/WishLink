package com.example.demo.scraper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class GenericScraper {

    public ScrapedProduct scrape(String url) throws Exception {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept-Language", "en-US,en;q=0.9")
                .timeout(15000)
                .get();

        // Use Open Graph / meta tags as generic fallback
        String name = getAttr(doc, "meta[property='og:title']", "content");
        if (name.isEmpty()) name = doc.title();

        String imageUrl = getAttr(doc, "meta[property='og:image']", "content");

        String priceText = getAttr(doc, "meta[property='product:price:amount']", "content");
        if (priceText.isEmpty()) priceText = getAttr(doc, "meta[itemprop='price']", "content");

        String platform = extractPlatform(url);

        return ScrapedProduct.builder()
                .productName(name.trim())
                .price(parsePrice(priceText))
                .originalPrice(null)
                .imageUrl(imageUrl)
                .productUrl(url)
                .platform(platform)
                .rating(null)
                .availability("Unknown")
                .build();
    }

    private String extractPlatform(String url) {
        if (url.contains("meesho.com")) return "MEESHO";
        if (url.contains("ajio.com")) return "AJIO";
        if (url.contains("snapdeal.com")) return "SNAPDEAL";
        if (url.contains("nykaa.com")) return "NYKAA";
        if (url.contains("jiomart.com")) return "JIOMART";
        return "OTHER";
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
}
