package com.example.flightbooking.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "error_logs")
@Data
@NoArgsConstructor
public class ErrorLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "method_name", nullable = false)
    private String methodName;

    @Column(name = "exception_message", length = 1000)
    private String exceptionMessage;

    public ErrorLog(LocalDateTime timestamp, String methodName, String exceptionMessage) {
        this.timestamp = timestamp;
        this.methodName = methodName;
        this.exceptionMessage = exceptionMessage;
    }
}
