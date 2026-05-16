package com.campus.event.service;

import com.campus.event.dto.FeedbackDTO;
import com.campus.event.exception.ResourceNotFoundException;
import com.campus.event.model.entity.Event;
import com.campus.event.model.entity.Feedback;
import com.campus.event.model.entity.Student;
import com.campus.event.repository.FeedbackRepository;
import com.campus.event.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final EventService eventService;
    private final StudentRepository studentRepository;

    public Feedback submitFeedback(FeedbackDTO dto) {
        Event event = eventService.getEventById(dto.getEventId());
        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Feedback feedback = new Feedback();
        feedback.setEvent(event);
        feedback.setStudent(student);
        feedback.setRating(dto.getRating());
        feedback.setComments(dto.getComments());

        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getFeedbackForEvent(Long eventId) {
        return feedbackRepository.findByEventId(eventId);
    }

    public Double getAverageRatingForEvent(Long eventId) {
        Double avg = feedbackRepository.getAverageRatingForEvent(eventId);
        return avg != null ? avg : 0.0;
    }
}
