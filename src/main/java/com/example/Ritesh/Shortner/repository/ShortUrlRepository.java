package com.example.Ritesh.Shortner.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.example.Ritesh.Shortner.entity.ShortUrl;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {

    Optional<ShortUrl> findByShortCode(String shortCode);

    Optional<ShortUrl> findByOriginalUrl(String originalUrl);

}
