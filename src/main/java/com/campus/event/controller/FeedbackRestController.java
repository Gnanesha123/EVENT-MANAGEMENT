package com.campus.event.controller;

import com.campus.event.dto.FeedbackDTO;
import com.campus.event.model.entity.Feedback;
import com.campus.event.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackRestController {

    private final FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<Feedback> submitFeedback(@Valid @RequestBody FeedbackDTO dto) {
        return new ResponseEntity<>(feedbackService.submitFeedback(dto), HttpStatus.CREATED);
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<Feedback>> getFeedbackForEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(feedbackService.getFeedbackForEvent(eventId));
    }
}
