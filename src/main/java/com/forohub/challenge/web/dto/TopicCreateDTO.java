package com.forohub.challenge.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TopicCreateDTO(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 4000) String message,
        @NotBlank @Size(max = 120) String author,
        @NotBlank @Size(max = 120) String course
) {}
