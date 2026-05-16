package com.campus.event.service;

import com.campus.event.dto.RegistrationDTO;
import com.campus.event.exception.DuplicateRegistrationException;
import com.campus.event.exception.ResourceNotFoundException;
import com.campus.event.model.entity.Event;
import com.campus.event.model.entity.Registration;
import com.campus.event.model.entity.Student;
import com.campus.event.repository.RegistrationRepository;
import com.campus.event.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final StudentRepository studentRepository;
    private final EventService eventService;

    @Transactional
    public Registration registerStudent(RegistrationDTO dto) {
        Event event = eventService.getEventById(dto.getEventId());

        Optional<Student> studentOpt = studentRepository.findByEmail(dto.getEmail());
        Student student;
        if (studentOpt.isPresent()) {
            student = studentOpt.get();
        } else {
            student = new Student();
            student.setName(dto.getName());
            student.setEmail(dto.getEmail());
            student.setPhone(dto.getPhone());
            student = studentRepository.save(student);
        }

        if (registrationRepository.existsByStudentIdAndEventId(student.getId(), event.getId())) {
            throw new DuplicateRegistrationException("You are already registered for this event.");
        }

        Registration registration = new Registration();
        registration.setStudent(student);
        registration.setEvent(event);
        return registrationRepository.save(registration);
    }

    public List<Registration> getStudentRegistrations(String email) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with email: " + email));
        return registrationRepository.findByStudentId(student.getId());
    }

    public void cancelRegistration(Long registrationId) {
        if (!registrationRepository.existsById(registrationId)) {
            throw new ResourceNotFoundException("Registration not found");
        }
        registrationRepository.deleteById(registrationId);
    }
    
    public long getRegistrationCountForEvent(Long eventId) {
        return registrationRepository.countByEventId(eventId);
    }

    public List<Registration> getRegistrationsForEvent(Long eventId) {
        return registrationRepository.findByEventId(eventId);
    }
}
