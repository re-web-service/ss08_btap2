package com.example.flightbooking.service;

import com.example.flightbooking.entity.Flight;
import com.example.flightbooking.entity.Ticket;
import com.example.flightbooking.repository.FlightRepository;
import com.example.flightbooking.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FlightBookingService {

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    @Transactional
    public Ticket bookTicket(String flightNumber, String passengerName) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new RuntimeException("Chuyến bay không tồn tại!"));

        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("Chuyến bay đã hết ghế trống!");
        }

        // Cập nhật số lượng ghế
        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        // Tạo thông tin vé
        Ticket ticket = new Ticket();
        ticket.setFlightId(flight.getId());
        ticket.setPassengerName(passengerName); // Nhận chuỗi đã được Aspect chuẩn hóa
        ticket.setStatus("BOOKED");

        return ticketRepository.save(ticket);
    }

    @Transactional
    public void cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Vé máy bay không tồn tại!"));

        if ("CANCELED".equals(ticket.getStatus())) {
            throw new RuntimeException("Vé này đã được hủy trước đó!");
        }

        // Logic kiểm tra thời gian < 24h đã được xử lý bởi @Before Aspect chặn từ trước

        ticket.setStatus("CANCELED");
        ticketRepository.save(ticket);
    }
}
