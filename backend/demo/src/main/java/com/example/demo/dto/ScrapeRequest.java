package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ScrapeRequest {

    @NotBlank(message = "URL is required")
    private String url;
}
