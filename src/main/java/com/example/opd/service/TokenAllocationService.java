package com.example.opd.service;

import com.example.opd.dto.BookingRequest;
import com.example.opd.exception.OpdException;
import com.example.opd.model.*;
import com.example.opd.repository.DoctorRepository;
import com.example.opd.repository.TimeSlotRepository;
import com.example.opd.repository.TokenRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TokenAllocationService {

    private final TokenRepository tokenRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final DoctorRepository doctorRepository;

    public TokenAllocationService(TokenRepository tokenRepository, TimeSlotRepository timeSlotRepository,
            DoctorRepository doctorRepository) {
        this.tokenRepository = tokenRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.doctorRepository = doctorRepository;
    }

    public Token bookToken(BookingRequest bookingReq) {
        TimeSlot slot = timeSlotRepository.findById(bookingReq.getSlotId())
                .orElseThrow(() -> new OpdException("Slot not found"));

        if (slot.hasSpace()) {
            Token token = new Token(bookingReq.getPatientName(), bookingReq.getSource(), slot);
            token = tokenRepository.save(token);
            slot.getTokens().add(token);
            return token;
        }

        // Slot is full. If it's an emergency, we might need to make space.
        if (bookingReq.getSource() == TokenSource.EMERGENCY) {
            return processEmergencyBooking(slot, bookingReq.getPatientName());
        }

        throw new OpdException("Slot is full. Please try another slot.");
    }

    public Token addEmergency(Long doctorId, String patientName) {
        // Grab the first available slot or the current one
        List<TimeSlot> slots = timeSlotRepository.findFutureSlotsForDoctor(doctorId, LocalDateTime.now());
        if (slots.isEmpty()) {
            throw new OpdException("No slots available for doctor");
        }

        TimeSlot currentSlot = slots.get(0);

        if (currentSlot.hasSpace()) {
            return tokenRepository.save(new Token(patientName, TokenSource.EMERGENCY, currentSlot));
        } else {
            return processEmergencyBooking(currentSlot, patientName);
        }
    }

    private Token processEmergencyBooking(TimeSlot slot, String patientName) {
        // We need to find the lowest priority token to bump
        List<Token> bookedTokens = slot.getTokens().stream()
                .filter(t -> t.getStatus() == TokenStatus.BOOKED)
                .sorted(Comparator.comparingInt(Token::getPriorityScore)
                        .thenComparing(Token::getBookingTime))
                .toList();

        if (bookedTokens.isEmpty()) {
            // Should theoretically be caught by hasSpace check, but safe fallback
            Token token = new Token(patientName, TokenSource.EMERGENCY, slot);
            return tokenRepository.save(token);
        }

        Token tokenToBump = bookedTokens.get(0);

        if (tokenToBump.getSource() == TokenSource.EMERGENCY) {
            throw new OpdException("Cannot book: All slots are already filled with Emergency patients.");
        }

        // Push the bumped token to the next available slot
        reallocateToken(tokenToBump);

        // Now we can reuse the space
        Token newEmergencyToken = new Token(patientName, TokenSource.EMERGENCY, slot);
        newEmergencyToken = tokenRepository.save(newEmergencyToken);
        slot.getTokens().add(newEmergencyToken);

        return newEmergencyToken;
    }

    private void reallocateToken(Token token) {
        Doctor doctor = token.getSlot().getDoctor();
        LocalDateTime searchFrom = token.getSlot().getStartTime().plusMinutes(1);

        List<TimeSlot> futureSlots = timeSlotRepository.findFutureSlotsForDoctor(doctor.getId(), searchFrom);

        for (TimeSlot nextSlot : futureSlots) {
            if (nextSlot.hasSpace()) {
                // Determine if we can just move it
                token.getSlot().getTokens().remove(token);
                token.setSlot(nextSlot);
                tokenRepository.save(token);
                nextSlot.getTokens().add(token);
                return;
            } else {
                // Check if we can bump someone in the next slot who has lower priority
                // e.g. if we are moving a PAID patient, we can bump a CHECKUP patient
                boolean possibleToBump = nextSlot.getTokens().stream()
                        .filter(t -> t.getStatus() == TokenStatus.BOOKED)
                        .anyMatch(t -> t.getPriorityScore() < token.getPriorityScore());

                if (possibleToBump) {
                    Token nextCandidate = nextSlot.getTokens().stream()
                            .filter(t -> t.getStatus() == TokenStatus.BOOKED)
                            .min(Comparator.comparingInt(Token::getPriorityScore)
                                    .thenComparing(Token::getBookingTime))
                            .orElseThrow();

                    reallocateToken(nextCandidate); // Recursive bump

                    token.getSlot().getTokens().remove(token);
                    token.setSlot(nextSlot);
                    tokenRepository.save(token);
                    nextSlot.getTokens().add(token);
                    return;
                }
            }
        }

        throw new OpdException(
                "Critical: No slots available to reallocate patient " + token.getPatientName());
    }

    public void cancelToken(Long tokenId) {
        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new OpdException("Token not found"));
        token.setStatus(TokenStatus.CANCELLED);
        tokenRepository.save(token);
    }
}
