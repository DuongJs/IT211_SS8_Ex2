package com.example.b2.aspect;

import com.example.b2.dto.BookTicketRequest;
import com.example.b2.entity.ErrorLog;
import com.example.b2.repository.ErrorLogRepository;
import com.example.b2.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class TicketAspect {

    private final TicketRepository ticketRepository;
    private final ErrorLogRepository errorLogRepository;

    @Around("execution(* com.example.b2.service.TicketService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof BookTicketRequest) {
                BookTicketRequest req = (BookTicketRequest) args[i];
                if (req.getPassengerName() != null) {
                    req.setPassengerName(req.getPassengerName().trim().toUpperCase());
                }
                args[i] = req;
            }
        }
        return joinPoint.proceed(args);
    }

    @Before("execution(* com.example.b2.service.TicketService.cancelTicket(Long)) && args(ticketId)")
    public void validateCancellation(Long ticketId) {
        Integer hoursUntilDeparture = ticketRepository.getHoursUntilDeparture(ticketId);
        if (hoursUntilDeparture != null && hoursUntilDeparture < 24) {
            throw new RuntimeException("Không thể hủy vé vì thời gian khởi hành dưới 24 giờ");
        }
    }

    @AfterThrowing(pointcut = "execution(* com.example.b2.service.TicketService.*(..))", throwing = "ex")
    public void logError(JoinPoint joinPoint, Throwable ex) {
        ErrorLog errorLog = ErrorLog.builder()
                .timestamp(LocalDateTime.now())
                .methodName(joinPoint.getSignature().toShortString())
                .exceptionMessage(ex.getMessage() != null ? ex.getMessage() : ex.getClass().getName())
                .build();
        errorLogRepository.save(errorLog);
    }
}

