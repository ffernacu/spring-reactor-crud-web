package pe.ffernacu.spring_reactor.exception;

import java.time.LocalDateTime;

public record CustomErrorResponse(LocalDateTime dateTime, String message)
{
}
