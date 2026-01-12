package com.example.Ritesh.Shortner.service;

import com.example.Ritesh.Shortner.entity.ShortUrl;
import com.example.Ritesh.Shortner.repository.ShortUrlRepository;
import com.example.Ritesh.Shortner.util.ShortCodeGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UrlShortenerService {

    private final ShortUrlRepository repository;
    private final ShortCodeGenerator codeGenerator;

    public UrlShortenerService(ShortUrlRepository repository, ShortCodeGenerator codeGenerator) {
        this.repository = repository;
        this.codeGenerator = codeGenerator;
    }

    @Transactional
    public ShortUrl createShortUrl(String originalUrl) {
        // return existing if the original URL was already shortened
        Optional<ShortUrl> existing = repository.findByOriginalUrl(originalUrl);
        if (existing.isPresent()) {
            return existing.get();
        }

        // generate unique short code (handle collisions)
        String code;
        int attempts = 0;
        final int maxAttempts = 50;
        do {
            if (++attempts > maxAttempts) {
                throw new IllegalStateException("Unable to generate unique short code after " + maxAttempts + " attempts");
            }
            code = codeGenerator.generate();
        } while (repository.findByShortCode(code).isPresent());

        ShortUrl shortUrl = new ShortUrl();
        shortUrl.setOriginalUrl(originalUrl);
        shortUrl.setShortCode(code);
        // expiredAt left null; createdAt will be set by entity @PrePersist

        return repository.save(shortUrl);
    }

    @Transactional(readOnly = true)
    public Optional<String> getOriginalUrl(String shortCode) {
        return repository.findByShortCode(shortCode).map(ShortUrl::getOriginalUrl);
    }
}
