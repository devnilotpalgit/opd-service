package com.example.opd.repository;

import com.example.opd.model.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    @Query("SELECT ts FROM TimeSlot ts WHERE ts.doctor.id = :doctorId AND ts.startTime >= :now ORDER BY ts.startTime ASC")
    List<TimeSlot> findFutureSlotsForDoctor(@Param("doctorId") Long doctorId, @Param("now") LocalDateTime now);
}
