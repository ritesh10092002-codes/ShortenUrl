package com.example.Ritesh.Shortner.controller;

import com.example.Ritesh.Shortner.DTO.ShorternUrlRequest;
import com.example.Ritesh.Shortner.entity.ShortUrl;
import com.example.Ritesh.Shortner.service.UrlShortenerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;

@Controller
public class UrlShortenerController {

    private final UrlShortenerService service;

    public UrlShortenerController(UrlShortenerService service) {
        this.service = service;
    }

    @GetMapping(path = "/")
    public String showForm() {
        // Return the template name located at src/main/resources/templates/index.html
        return "index";
    }

    @PostMapping(path = "/shorten", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE, produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> shorten(@Valid ShorternUrlRequest requestBody, BindingResult bindingResult, HttpServletRequest servletRequest) {
        if (bindingResult.hasErrors()) {
            String errorHtml = "<!doctype html>\n" +
                    "<html><head><meta charset=\"utf-8\"><title>URL Shortener - Error</title></head>\n" +
                    "<body>\n" +
                    "<h1>Validation error</h1>\n" +
                    "<p>Provided URL is invalid. Make sure it starts with http:// or https:// and is not blank.</p>\n" +
                    "<a href=\"/\">Back</a>\n" +
                    "</body></html>";
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_HTML).body(errorHtml);
        }

        ShortUrl created = service.createShortUrl(requestBody.getUrl());

        String shortLink = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/{code}")
                .buildAndExpand(created.getShortCode())
                .toUriString();

        String resultHtml = "<!doctype html>\n" +
                "<html><head><meta charset=\"utf-8\"><title>Shortened URL</title></head>\n" +
                "<body>\n" +
                "<h1>Shortened URL</h1>\n" +
                "<p>Original: <a href=\"" + created.getOriginalUrl() + "\">" + created.getOriginalUrl() + "</a></p>\n" +
                "<p>Short: <a href=\"" + shortLink + "\">" + shortLink + "</a></p>\n" +
                "<p>Created at: " + created.getCreatedAt() + "</p>\n" +
                "<p><a href=\"/\">Shorten another</a></p>\n" +
                "</body></html>";

        return ResponseEntity.status(HttpStatus.CREATED).contentType(MediaType.TEXT_HTML).body(resultHtml);
    }

    @GetMapping(path = "/{shortCode}")
    public ResponseEntity<Void> redirectToOriginal(@PathVariable String shortCode) {
        Optional<String> original = service.getOriginalUrl(shortCode);
        if (original.isPresent()) {
            URI location = URI.create(original.get());
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(location);
            return new ResponseEntity<>(headers, HttpStatus.FOUND);
        }
        return ResponseEntity.notFound().build();
    }
}
