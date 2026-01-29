package com.example.opd.dto;

import com.example.opd.model.TokenSource;
import lombok.Data;

@Data
public class BookingRequest {
    private Long doctorId;
    private Long slotId;
    private String patientName;
    private TokenSource source;
}
