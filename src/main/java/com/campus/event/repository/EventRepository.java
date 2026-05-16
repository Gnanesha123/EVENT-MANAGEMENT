package com.campus.event.repository;

import com.campus.event.model.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByDateGreaterThanEqualOrderByDateAscTimeAsc(LocalDate date);
    List<Event> findByDepartment(String department);
    List<Event> findByEventType(String eventType);
}
