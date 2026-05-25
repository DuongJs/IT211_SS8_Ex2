package com.example.b2.service;

import com.example.b2.dto.BookTicketRequest;
import com.example.b2.entity.Flight;
import com.example.b2.entity.Ticket;
import com.example.b2.repository.FlightRepository;
import com.example.b2.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    @Transactional
    public Ticket bookTicket(BookTicketRequest request) {
        Flight flight = flightRepository.findByFlightNumber(request.getFlightNumber())
                .orElseThrow(() -> new RuntimeException("Tuyến bay không tồn tại"));

        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("Chuyến bay đã hết chỗ");
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Ticket ticket = Ticket.builder()
                .passengerName(request.getPassengerName())
                .flightId(flight.getId())
                .status("BOOKED")
                .build();

        return ticketRepository.save(ticket);
    }

    @Transactional
    public void cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vé"));

        if ("CANCELED".equals(ticket.getStatus())) {
            throw new RuntimeException("Vé đã bị hủy trước đó");
        }

        ticket.setStatus("CANCELED");
        ticketRepository.save(ticket);

        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new RuntimeException("Tuyến bay không tồn tại"));
        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        flightRepository.save(flight);
    }
}

