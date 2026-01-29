package com.example.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
public class TimeSlot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private int maxCapacity;

    @OneToMany(mappedBy = "slot", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @ToString.Exclude
    private List<Token> tokens = new ArrayList<>();

    public TimeSlot(Doctor doctor, LocalDateTime startTime, LocalDateTime endTime, int maxCapacity) {
        this.doctor = doctor;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxCapacity = maxCapacity;
    }

    public boolean hasSpace() {
        // Need to count only valid bookings, ignored CANCELLED ones
        long activeTokens = tokens.stream()
                .filter(t -> t.getStatus() == TokenStatus.BOOKED)
                .count();
        return activeTokens < maxCapacity;
    }
}
