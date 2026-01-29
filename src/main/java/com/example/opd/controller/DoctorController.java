package com.example.opd.controller;

import com.example.opd.model.Doctor;
import com.example.opd.model.TimeSlot;
import com.example.opd.repository.DoctorRepository;
import com.example.opd.repository.TimeSlotRepository;
import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorRepository doctorRepository;
    private final TimeSlotRepository timeSlotRepository;

    public DoctorController(DoctorRepository doctorRepository, TimeSlotRepository timeSlotRepository) {
        this.doctorRepository = doctorRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    @PostMapping
    public Doctor createDoctor(@RequestBody Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    @PostMapping("/{id}/slots")
    public List<TimeSlot> createSlots(@PathVariable Long id, @RequestBody List<SlotRequest> slotRequests) {
        Doctor doctor = doctorRepository.findById(id).orElseThrow();
        List<TimeSlot> slots = slotRequests.stream()
                .map(req -> new TimeSlot(doctor, req.startTime, req.endTime, req.capacity))
                .toList();
        return timeSlotRepository.saveAll(slots);
    }

    @GetMapping("/{id}/schedule")
    public List<TimeSlot> getSchedule(@PathVariable Long id) {
        return timeSlotRepository.findFutureSlotsForDoctor(id, LocalDateTime.now().minusHours(24)); // Show recent
                                                                                                    // history too
    }

    @Data
    static class SlotRequest {
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private int capacity;
    }
}
