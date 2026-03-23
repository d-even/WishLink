package com.example.demo.service;

import com.example.demo.scraper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScraperService {

    private final AmazonScraper amazonScraper;
    private final FlipkartScraper flipkartScraper;
    private final MyntraScraper myntraScraper;
    private final GenericScraper genericScraper;

    public ScrapedProduct scrape(String url) throws Exception {
        String lowerUrl = url.toLowerCase();

        if (lowerUrl.contains("amazon.in") || lowerUrl.contains("amazon.com")) {
            return amazonScraper.scrape(url);
        } else if (lowerUrl.contains("flipkart.com")) {
            return flipkartScraper.scrape(url);
        } else if (lowerUrl.contains("myntra.com")) {
            return myntraScraper.scrape(url);
        } else {
            return genericScraper.scrape(url);
        }
    }
}
