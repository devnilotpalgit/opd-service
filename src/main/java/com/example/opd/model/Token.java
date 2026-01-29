package com.example.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
public class Token {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String patientName;

    @Enumerated(EnumType.STRING)
    private TokenSource source;

    @Enumerated(EnumType.STRING)
    private TokenStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "time_slot_id")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties("tokens")
    private TimeSlot slot;

    private int priorityScore;
    private LocalDateTime bookingTime;

    public Token(String patientName, TokenSource source, TimeSlot slot) {
        this.patientName = patientName;
        this.source = source;
        this.slot = slot;
        this.status = TokenStatus.BOOKED;
        this.priorityScore = source.getPriorityScore();
        this.bookingTime = LocalDateTime.now();
    }
}
