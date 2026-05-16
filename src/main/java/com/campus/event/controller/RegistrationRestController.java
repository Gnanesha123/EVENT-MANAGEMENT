package com.campus.event.controller;

import com.campus.event.dto.RegistrationDTO;
import com.campus.event.model.entity.Registration;
import com.campus.event.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RegistrationRestController {

    private final RegistrationService registrationService;

    @PostMapping("/register")
    public ResponseEntity<Registration> registerForEvent(@Valid @RequestBody RegistrationDTO dto) {
        return new ResponseEntity<>(registrationService.registerStudent(dto), HttpStatus.CREATED);
    }

    @GetMapping("/registrations/{email}")
    public ResponseEntity<List<Registration>> getRegistrations(@PathVariable String email) {
        return ResponseEntity.ok(registrationService.getStudentRegistrations(email));
    }
}
