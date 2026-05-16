package com.campus.event.controller;

import com.campus.event.dto.RegistrationDTO;
import com.campus.event.exception.DuplicateRegistrationException;
import com.campus.event.model.entity.Event;
import com.campus.event.model.entity.Student;
import com.campus.event.service.EventService;
import com.campus.event.service.RegistrationService;
import com.campus.event.service.StudentService;
import com.campus.event.service.OtpService;
import com.campus.event.service.EmailService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final EventService eventService;
    private final RegistrationService registrationService;
    private final StudentService studentService;
    private final OtpService otpService;
    private final EmailService emailService;

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            return "redirect:/admin";
        }

        model.addAttribute("events", eventService.getUpcomingEvents());
        model.addAttribute("isAuthenticated", true);
        model.addAttribute("isAdmin", false);
        return "index";
    }

    @GetMapping("/event/{id}")
    public String eventDetails(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.getEventById(id));
        return "event-details";
    }

    @GetMapping("/register/{eventId}")
    public String showRegistrationForm(@PathVariable Long eventId, Authentication authentication, Model model) {
        Event event = eventService.getEventById(eventId);
        RegistrationDTO dto = new RegistrationDTO();
        dto.setEventId(eventId);
        
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            Student student = studentService.findByEmail(email);
            if (student != null) {
                dto.setName(student.getName());
                dto.setEmail(student.getEmail());
                dto.setPhone(student.getPhone());
            }
        }
        
        model.addAttribute("event", event);
        model.addAttribute("registrationDTO", dto);
        return "register";
    }

    @PostMapping("/register/send-otp")
    public String sendOtp(@ModelAttribute("registrationDTO") RegistrationDTO dto, Model model) {
        String otp = otpService.generateAndStoreOtp(dto.getEmail());
        emailService.sendOtpEmail(dto.getEmail(), otp);
        
        model.addAttribute("event", eventService.getEventById(dto.getEventId()));
        model.addAttribute("registrationDTO", dto);
        model.addAttribute("otpSent", true);
        model.addAttribute("successMessage", "OTP sent to " + dto.getEmail() + ". Please enter it below.");
        return "register";
    }

    @PostMapping("/register/submit")
    public String submitRegistration(@Valid @ModelAttribute("registrationDTO") RegistrationDTO dto, 
                                     BindingResult result, 
                                     Model model, 
                                     RedirectAttributes redirectAttributes) {
        if (result.hasErrors() || dto.getOtp() == null || dto.getOtp().isEmpty()) {
            model.addAttribute("event", eventService.getEventById(dto.getEventId()));
            model.addAttribute("otpSent", true);
            if (dto.getOtp() == null || dto.getOtp().isEmpty()) {
                model.addAttribute("errorMessage", "OTP is required.");
            }
            return "register";
        }
        
        if (!otpService.verifyOtp(dto.getEmail(), dto.getOtp())) {
            model.addAttribute("event", eventService.getEventById(dto.getEventId()));
            model.addAttribute("errorMessage", "Invalid or expired OTP.");
            model.addAttribute("otpSent", true);
            return "register";
        }

        try {
            registrationService.registerStudent(dto);
            emailService.sendRegistrationConfirmation(dto.getEmail(), dto.getName(), eventService.getEventById(dto.getEventId()));
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful! A confirmation email has been sent.");
            return "redirect:/event/" + dto.getEventId();
        } catch (DuplicateRegistrationException ex) {
            model.addAttribute("event", eventService.getEventById(dto.getEventId()));
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/my-registrations")
    public String viewMyRegistrations(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        String email = authentication.getName();
        try {
            model.addAttribute("registrations", registrationService.getStudentRegistrations(email));
            model.addAttribute("email", email);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "No registrations found.");
        }
        return "my-registrations";
    }

    @PostMapping("/registrations/cancel/{id}")
    public String cancelRegistration(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        registrationService.cancelRegistration(id);
        redirectAttributes.addFlashAttribute("successMessage", "Registration cancelled successfully.");
        return "redirect:/my-registrations";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("student", new Student());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("student") Student student, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "signup";
        }
        try {
            studentService.saveStudent(student);
            redirectAttributes.addFlashAttribute("successMessage", "Account created successfully! Please login.");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Email already exists.");
            return "signup";
        }
    }
}
