package com.forohub.challenge.domain.topic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;

public interface TopicRepository extends JpaRepository<Topic, Long> {

    boolean existsByTitleIgnoreCaseAndMessageIgnoreCase(String title, String message);

    Page<Topic> findByCourseContainingIgnoreCase(String course, Pageable pageable);

    @Query("select t from Topic t where lower(t.course) like lower(concat('%', :course, '%')) " +
            "and t.createdAt between :start and :end")
    Page<Topic> searchByCourseAndYear(String course, LocalDateTime start, LocalDateTime end, Pageable pageable);
}
