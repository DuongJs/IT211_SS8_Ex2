package com.example.b2.controller;

import com.example.b2.dto.BookTicketRequest;
import com.example.b2.entity.Ticket;
import com.example.b2.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping("/book")
    public ResponseEntity<Ticket> bookTicket(@Valid @RequestBody BookTicketRequest request) {
        if (request.getPassengerName() == null || request.getPassengerName().isEmpty()) {
            throw new IllegalArgumentException("Tên hành khách không được null hoặc rỗng");
        }
        Ticket ticket = ticketService.bookTicket(request);
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<String> cancelTicket(@PathVariable Long ticketId) {
        ticketService.cancelTicket(ticketId);
        return ResponseEntity.ok("Hủy vé thành công");
    }
}
