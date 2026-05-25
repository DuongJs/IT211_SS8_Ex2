package com.example.b2.repository;

import com.example.b2.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query(value = "SELECT TIMESTAMPDIFF(HOUR, CURRENT_TIMESTAMP, f.departure_time) " +
                   "FROM flight f JOIN ticket t ON f.id = t.flight_id WHERE t.id = :ticketId", nativeQuery = true)
    Integer getHoursUntilDeparture(@Param("ticketId") Long ticketId);
}
