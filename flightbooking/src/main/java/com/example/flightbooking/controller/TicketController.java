package com.example.flightbooking.controller;

import com.example.flightbooking.dto.BookTicketRequest;
import com.example.flightbooking.entity.Ticket;
import com.example.flightbooking.service.FlightBookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final FlightBookingService bookingService;

    @PostMapping("/book")
    public ResponseEntity<Ticket> bookTicket(@Valid @RequestBody BookTicketRequest request) {
        Ticket ticket = bookingService.bookTicket(request.getFlightNumber(), request.getPassengerName());
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<String> cancelTicket(@PathVariable Long ticketId) {
        bookingService.cancelTicket(ticketId);
        return ResponseEntity.ok("Hủy vé thành công!");
    }
}