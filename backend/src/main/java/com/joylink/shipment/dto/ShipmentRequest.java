package com.joylink.shipment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShipmentRequest(
        @NotBlank @Size(max = 80) String carrier,
        @NotBlank @Size(max = 100) String trackingNo) {
}
