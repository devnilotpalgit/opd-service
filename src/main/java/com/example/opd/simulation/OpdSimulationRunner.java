package com.example.opd.simulation;

import com.example.opd.model.*;
import com.example.opd.repository.DoctorRepository;
import com.example.opd.repository.TimeSlotRepository;
import com.example.opd.service.TokenAllocationService;
import com.example.opd.dto.BookingRequest;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OpdSimulationRunner implements CommandLineRunner {

    private final DoctorRepository doctorRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final TokenAllocationService tokenService;

    public OpdSimulationRunner(DoctorRepository doctorRepository, TimeSlotRepository timeSlotRepository,
            TokenAllocationService tokenService) {
        this.doctorRepository = doctorRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.tokenService = tokenService;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n\n=================================================");
        System.out.println("   STARTING OPD SIMULATION DEMO");
        System.out.println("=================================================\n");

        // 1. Setup Doctors
        if (doctorRepository.count() == 0) {
            Doctor drSmith = doctorRepository.save(new Doctor("Dr. Smith (Cardio)"));
            Doctor drJones = doctorRepository.save(new Doctor("Dr. Jones (Ortho)"));

            System.out.println("--> Created Doctors: " + drSmith.getName() + ", " + drJones.getName());

            // 2. Setup Slots
            LocalDateTime now = LocalDateTime.now();

            // Create a small slot for Dr. Smith with capacity 1 to demonstrate bumping
            // easily
            TimeSlot slot1 = new TimeSlot(drSmith, now.plusMinutes(10), now.plusMinutes(40), 1);
            slot1 = timeSlotRepository.save(slot1);

            // Create a next slot for Dr. Smith to accept the bumped patient
            TimeSlot slot2 = new TimeSlot(drSmith, now.plusMinutes(40), now.plusMinutes(70), 2);
            slot2 = timeSlotRepository.save(slot2);

            System.out.println("--> Created Slots for Dr. Smith: ");
            System.out.println("    Slot A (Capacity 1): " + slot1.getId());
            System.out.println("    Slot B (Capacity 2): " + slot2.getId());

            // 3. Book the first slot full
            System.out.println("\n[SCENARIO 1] Booking Slot A to capacity...");
            BookingRequest req1 = new BookingRequest();
            req1.setDoctorId(drSmith.getId());
            req1.setSlotId(slot1.getId());
            req1.setPatientName("John Doe (Regular Checkup)");
            req1.setSource(TokenSource.WALK_IN); // Low priority

            Token t1 = tokenService.bookToken(req1);
            System.out.println(
                    "    Booked: " + t1.getPatientName() + " [ID: " + t1.getId() + "] Status: " + t1.getStatus());

            // 4. Try to book another Regular patient (Should fail)
            System.out.println("\n[SCENARIO 2] Trying to book another Regular patient in full Slot A...");
            BookingRequest req2 = new BookingRequest();
            req2.setSlotId(slot1.getId());
            req2.setPatientName("Jane Regular");
            req2.setSource(TokenSource.ONLINE);

            try {
                tokenService.bookToken(req2);
            } catch (Exception e) {
                System.out.println("    Expected Error: " + e.getMessage());
            }

            // 5. Emergency Insertion
            System.out.println("\n[SCENARIO 3] EMERGENCY Patient arrives for Slot A!");
            System.out.println(
                    "    Dr. Smith needs to see an Emergency patient NOW. John Doe (Walk-in) should get bumped.");

            Token emergencyToken = tokenService.addEmergency(drSmith.getId(), "EMERGENCY BOB");

            System.out.println("    Booked Emergency: " + emergencyToken.getPatientName() + " [Slot: "
                    + emergencyToken.getSlot().getId() + "]");

            // 6. Verify Bump
            // We need to fetch the bumped token again to see its new slot
            // Since our service object 't1' is stale memory-wise, we might see it in the
            // repo
            // (In a real app, we re-fetch)
            // But let's check Slot B's tokens
            TimeSlot slot2Refreshed = timeSlotRepository.findById(slot2.getId()).orElseThrow();
            System.out.println("\n--> Verifying Slot B Content (Should contain John Doe):");
            slot2Refreshed.getTokens()
                    .forEach(t -> System.out.println("    - " + t.getPatientName() + " (" + t.getSource() + ")"));

        } else {
            System.out.println("Data already exists. Skipping initialization.");
        }

        System.out.println("\n=================================================");
        System.out.println("   END SIMULATION");
        System.out.println("=================================================\n\n");
    }
}
