package com.example.urlshortener.web;

import com.example.urlshortener.service.UrlShortenerService;
import com.example.urlshortener.web.dto.ShortenRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final UrlShortenerService service;

    public ApiController(UrlShortenerService service) {
        this.service = service;
    }

    @PostMapping("/shorten")
    public ResponseEntity<?> shorten(@Valid @RequestBody ShortenRequest req, HttpServletRequest request) {
        var mapping = service.createShortUrl(req.getOriginalUrl(), req.getCustomAlias(), null);
        String base = request.getRequestURL().toString().replace(request.getRequestURI(), "");
        String shortUrl = base + "/" + mapping.getCode();
        return ResponseEntity.ok(new ShortResponse(shortUrl, mapping.getCode()));
    }

    record ShortResponse(String shortUrl, String code) {}
}
