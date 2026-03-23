package com.example.demo.scraper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class MyntraScraper {

    public ScrapedProduct scrape(String url) throws Exception {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept-Language", "en-US,en;q=0.9")
                .timeout(15000)
                .get();

        // Myntra is a React SPA — try to get data from script tags (JSON embedded)
        String scriptContent = "";
        for (Element script : doc.select("script")) {
            String src = script.html();
            if (src.contains("pdpData") || src.contains("productName")) {
                scriptContent = src;
                break;
            }
        }

        String name = "";
        BigDecimal price = null;
        BigDecimal originalPrice = null;
        String imageUrl = "";
        BigDecimal rating = null;

        // Try to extract from JSON in script
        if (!scriptContent.isEmpty()) {
            name = extractFromScript(scriptContent, "\"name\"\\s*:\\s*\"([^\"]+)\"");
            String priceStr = extractFromScript(scriptContent, "\"price\"\\s*:\\s*(\\d+)");
            String origPriceStr = extractFromScript(scriptContent, "\"mrp\"\\s*:\\s*(\\d+)");
            String ratingStr = extractFromScript(scriptContent, "\"overallRating\"\\s*:\\s*\"?([0-9.]+)\"?");
            imageUrl = extractFromScript(scriptContent, "\"src\"\\s*:\\s*\"(https://assets\\.myntassets[^\"]+)\"");

            price = parsePrice(priceStr);
            originalPrice = parsePrice(origPriceStr);
            rating = parseRating(ratingStr);
        }

        // Fallback: try meta tags
        if (name.isEmpty()) {
            name = getAttr(doc, "meta[property='og:title']", "content");
        }
        if (imageUrl.isEmpty()) {
            imageUrl = getAttr(doc, "meta[property='og:image']", "content");
        }

        return ScrapedProduct.builder()
                .productName(name.trim())
                .price(price)
                .originalPrice(originalPrice)
                .imageUrl(imageUrl)
                .productUrl(url)
                .platform("MYNTRA")
                .rating(rating)
                .availability("In Stock")
                .build();
    }

    private String extractFromScript(String script, String regex) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(script);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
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
