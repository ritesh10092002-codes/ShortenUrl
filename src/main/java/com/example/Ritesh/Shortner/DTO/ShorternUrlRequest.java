package com.example.Ritesh.Shortner.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShorternUrlRequest {

    @NotBlank(message = "url must not be blank")
    @Pattern(regexp = "https?://.+", message = "url must be a valid http or https URL")
    private String url;
}
