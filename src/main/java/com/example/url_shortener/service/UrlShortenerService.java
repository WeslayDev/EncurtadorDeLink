package com.example.urlshortener.service;

import com.example.urlshortener.domain.UrlMapping;
import com.example.urlshortener.domain.UrlMappingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UrlShortenerService {

    private final UrlMappingRepository repository;

    public UrlShortenerService(UrlMappingRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public UrlMapping createShortUrl(String rawUrl, String customAlias, LocalDateTime expiresAt) {
        String normalized = normalizeUrl(rawUrl);

        UrlMapping entity = new UrlMapping(normalized);
        entity.setExpiresAt(expiresAt);

        if (customAlias != null && !customAlias.isBlank()) {
            if (repository.existsByCode(customAlias)) {
                throw new IllegalArgumentException("Alias já está em uso.");
            }
            entity.setCode(customAlias);
            return repository.save(entity);
        }

        String code;
        int attempts = 0;
        do {
            code = generateRandomCode(6);
            attempts++;
            if (attempts > 10) {
                throw new IllegalStateException("Não foi possível gerar um código único, tente novamente.");
            }
        } while (repository.existsByCode(code));

        entity.setCode(code);
        return repository.save(entity);
    }

    @Transactional
    public String resolveOriginalUrl(String code) {
        UrlMapping mapping = repository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Código não encontrado."));

        if (mapping.getExpiresAt() != null && mapping.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Este link expirou.");
        }

        mapping.setHitCount(mapping.getHitCount() + 1);
        return mapping.getOriginalUrl();
    }

    public Optional<UrlMapping> findByCode(String code) {
        return repository.findByCode(code);
    }

    private String normalizeUrl(String raw) {
        try {
            String trimmed = raw.trim();
            if (!trimmed.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*$")) {
                trimmed = "https://" + trimmed;
            }
            URI uri = new URI(trimmed);
            if (uri.getScheme() == null || !(uri.getScheme().equalsIgnoreCase("http")
                    || uri.getScheme().equalsIgnoreCase("https"))) {
                throw new IllegalArgumentException("URL deve começar com http ou https.");
            }
            if (uri.getHost() == null) {
                throw new IllegalArgumentException("URL inválida.");
            }
            return uri.toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("URL inválida: " + e.getMessage());
        }
    }

    private String generateRandomCode(int length) {
        String alphabet = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int idx = (int) (Math.random() * alphabet.length());
            sb.append(alphabet.charAt(idx));
        }
        return sb.toString();
    }
}
