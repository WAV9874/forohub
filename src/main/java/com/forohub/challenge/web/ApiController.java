package com.forohub.challenge.web;

import com.forohub.challenge.domain.topic.Status;
import com.forohub.challenge.domain.topic.Topic;
import com.forohub.challenge.domain.topic.TopicRepository;
import com.forohub.challenge.security.TokenService;
import com.forohub.challenge.web.dto.*;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
public class ApiController {

    private final TopicRepository topicRepository;
    private final AuthenticationManager authManager;
    private final TokenService tokenService;

    // --- AUTH ---
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest request) {
        Authentication authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        String token = tokenService.generateToken(authentication.getName());
        return ResponseEntity.ok(TokenResponse.bearer(token));
    }

    // --- TOPICS ---
    @PostMapping("/topicos")
    @Transactional
    public ResponseEntity<TopicDetailDTO> create(@RequestBody @Valid TopicCreateDTO dto) {
        if (topicRepository.existsByTitleIgnoreCaseAndMessageIgnoreCase(dto.title(), dto.message())) {
            return ResponseEntity.badRequest().build();
        }
        Topic t = Topic.builder()
                .title(dto.title())
                .message(dto.message())
                .author(dto.author())
                .course(dto.course())
                .build();
        Topic saved = topicRepository.save(t);
        return ResponseEntity.ok(TopicDetailDTO.fromEntity(saved));
    }

    @GetMapping("/topicos")
    public ResponseEntity<Page<TopicListDTO>> list(
            @RequestParam(value = "course", required = false) String course,
            @RequestParam(value = "year", required = false) Integer year,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable
    ) {
        Page<TopicListDTO> page;
        if (course != null && year != null) {
            LocalDateTime start = LocalDate.of(year, 1, 1).atStartOfDay();
            LocalDateTime end = LocalDate.of(year, 12, 31).atTime(23, 59, 59);
            page = topicRepository.searchByCourseAndYear(course, start, end, pageable).map(TopicListDTO::fromEntity);
        } else if (course != null) {
            page = topicRepository.findByCourseContainingIgnoreCase(course, pageable).map(TopicListDTO::fromEntity);
        } else {
            page = topicRepository.findAll(pageable).map(TopicListDTO::fromEntity);
        }
        return ResponseEntity.ok(page);
    }

    @GetMapping("/topicos/{id}")
    public ResponseEntity<TopicDetailDTO> detail(@PathVariable Long id) {
        return topicRepository.findById(id)
                .map(t -> ResponseEntity.ok(TopicDetailDTO.fromEntity(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/topicos/{id}")
    @Transactional
    public ResponseEntity<TopicDetailDTO> update(@PathVariable Long id, @RequestBody @Valid TopicUpdateDTO dto) {
        return topicRepository.findById(id).map(t -> {
            if (!t.getTitle().equalsIgnoreCase(dto.title()) || !t.getMessage().equalsIgnoreCase(dto.message())) {
                if (topicRepository.existsByTitleIgnoreCaseAndMessageIgnoreCase(dto.title(), dto.message())) {
                    return ResponseEntity.badRequest().<TopicDetailDTO>build();
                }
            }
            t.setTitle(dto.title());
            t.setMessage(dto.message());
            t.setAuthor(dto.author());
            t.setCourse(dto.course());
            try {
                t.setStatus(Status.valueOf(dto.status().toUpperCase()));
            } catch (Exception ex) {
                t.setStatus(Status.OPEN);
            }
            return ResponseEntity.ok(TopicDetailDTO.fromEntity(t));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/topicos/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return topicRepository.findById(id).map(t -> {
            topicRepository.deleteById(id);
            return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
