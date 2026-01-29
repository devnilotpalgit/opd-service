package com.example.opd.controller;

import com.example.opd.dto.BookingRequest;
import com.example.opd.model.Token;
import com.example.opd.service.TokenAllocationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final TokenAllocationService tokenService;

    public BookingController(TokenAllocationService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping
    public Token bookToken(@RequestBody BookingRequest request) {
        return tokenService.bookToken(request);
    }

    @PostMapping("/emergency")
    public Token bookEmergency(@RequestParam Long doctorId, @RequestParam String patientName) {
        return tokenService.addEmergency(doctorId, patientName);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelToken(@PathVariable Long id) {
        tokenService.cancelToken(id);
        return ResponseEntity.ok().build();
    }
}
