package com.campus.event.controller;

import com.campus.event.model.entity.Event;
import com.campus.event.service.EventService;
import com.campus.event.service.RegistrationService;
import com.campus.event.model.entity.Registration;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final EventService eventService;
    private final RegistrationService registrationService;

    @GetMapping
    public String dashboard(Model model) {
        List<Event> events = eventService.getAllEvents();
        model.addAttribute("events", events);
        
        // Simple analytics
        model.addAttribute("totalEvents", events.size());
        
        long totalRegistrations = 0;
        Map<Long, List<Registration>> registrationsPerEvent = new HashMap<>();
        for (Event event : events) {
            List<Registration> regs = registrationService.getRegistrationsForEvent(event.getId());
            registrationsPerEvent.put(event.getId(), regs);
            totalRegistrations += regs.size();
        }
        model.addAttribute("totalRegistrations", totalRegistrations);
        model.addAttribute("registrationsPerEvent", registrationsPerEvent);
        
        return "admin-dashboard";
    }

    @GetMapping("/events/add")
    public String showAddEventForm(Model model) {
        model.addAttribute("event", new Event());
        return "add-event";
    }

    @PostMapping("/events/add")
    public String addEvent(@Valid @ModelAttribute("event") Event event, BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "add-event";
        }
        eventService.saveEvent(event);
        redirectAttributes.addFlashAttribute("successMessage", "Event added successfully!");
        return "redirect:/admin";
    }

    @GetMapping("/events/edit/{id}")
    public String showEditEventForm(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.getEventById(id));
        return "edit-event";
    }

    @PostMapping("/events/edit/{id}")
    public String editEvent(@PathVariable Long id, @Valid @ModelAttribute("event") Event event, BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "edit-event";
        }
        eventService.updateEvent(id, event);
        redirectAttributes.addFlashAttribute("successMessage", "Event updated successfully!");
        return "redirect:/admin";
    }

    @PostMapping("/events/delete/{id}")
    public String deleteEvent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        eventService.deleteEvent(id);
        redirectAttributes.addFlashAttribute("successMessage", "Event deleted successfully!");
        return "redirect:/admin";
    }
}
