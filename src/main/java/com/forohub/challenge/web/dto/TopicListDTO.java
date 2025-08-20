package com.forohub.challenge.web.dto;

import com.forohub.challenge.domain.topic.Status;
import com.forohub.challenge.domain.topic.Topic;

import java.time.LocalDateTime;

public record TopicListDTO(
        Long id,
        String title,
        String message,
        LocalDateTime createdAt,
        Status status,
        String author,
        String course
) {
    public static TopicListDTO fromEntity(Topic t) {
        return new TopicListDTO(t.getId(), t.getTitle(), t.getMessage(), t.getCreatedAt(), t.getStatus(), t.getAuthor(), t.getCourse());
    }
}
