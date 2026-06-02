package com.example.flightbooking.aspect;

import com.example.flightbooking.entity.ErrorLog;
import com.example.flightbooking.repository.ErrorLogRepository;
import com.example.flightbooking.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class FlightSystemAspect {

    private final TicketRepository ticketRepository;
    private final ErrorLogRepository errorLogRepository;

    @Around("execution(* com.example.flightbooking.service.FlightBookingService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();

        if (args.length >= 2 && args[1] instanceof String) {
            String rawName = (String) args[1];
            if (rawName != null) {
                String sanitizedName = rawName.trim().replaceAll("\\s+", " ").toUpperCase();
                args[1] = sanitizedName; // Thay đổi giá trị trong mảng tham số
                log.info("[AOP Sanitization] Chuẩn hóa tên hành khách: '{}' -> '{}'", rawName, sanitizedName);
            }
        }

        return joinPoint.proceed(args);
    }

    @Before("execution(* com.example.flightbooking.service.FlightBookingService.cancelTicket(..)) && args(ticketId)")
    public void enforceCancelRule(Long ticketId) {
        Integer result = ticketRepository.isLessThan24HoursBeforeDeparture(ticketId);

        if (result != null && result == 1) {
            log.warn("[AOP Rule Enforcement] Từ chối hủy vé ID: {}. Lý do: Sát giờ bay (< 24h).", ticketId);
            throw new RuntimeException("Không thể hủy vé! Thời gian tới giờ khởi hành còn lại ít hơn 24 giờ.");
        }
    }

    @AfterThrowing(pointcut = "execution(* com.example.flightbooking.service.FlightBookingService.*(..))", throwing = "ex")
    public void logServiceException(JoinPoint joinPoint, Throwable ex) {
        String methodName = joinPoint.getSignature().toShortString();
        String errorMessage = ex.getMessage();

        ErrorLog errorLog = new ErrorLog(LocalDateTime.now(), methodName, errorMessage);
        errorLogRepository.save(errorLog);

        log.error("[AOP Failure Logging] Đã ghi nhận lỗi tại hàm [{}]: {}", methodName, errorMessage);
    }
}
