package com.example.flightbooking.repository;

import com.example.flightbooking.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query(value = "SELECT (TIMESTAMPDIFF(HOUR, NOW(), f.departure_time) < 24) " +
            "FROM tickets t " +
            "JOIN flights f ON t.flight_id = f.id " +
            "WHERE t.id = :ticketId", nativeQuery = true)
    Integer isLessThan24HoursBeforeDeparture(@Param("ticketId") Long ticketId);
}
