package com.joylink.mail.controller;

import com.joylink.auth.service.CurrentUser;
import com.joylink.mail.dto.EmailDeliveryResponse;
import com.joylink.mail.service.ShipmentEmailService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders/{orderId}/shipment-email")
public class ShipmentEmailController {
    private final CurrentUser currentUser;
    private final ShipmentEmailService service;

    public ShipmentEmailController(CurrentUser currentUser, ShipmentEmailService service) {
        this.currentUser = currentUser;
        this.service = service;
    }

    @GetMapping
    public EmailDeliveryResponse get(@PathVariable long orderId, HttpServletRequest request) {
        currentUser.requireAdminId(request);
        return service.get(orderId);
    }

    @PostMapping
    public EmailDeliveryResponse send(@PathVariable long orderId, HttpServletRequest request) {
        currentUser.requireAdminId(request);
        return service.send(orderId);
    }
}
