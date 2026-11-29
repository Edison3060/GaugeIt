package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.service.TrendService.ReadUnavailableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Static bounded errors; never echo supplied values, SQL errors or stack traces. */
@RestControllerAdvice
public class LocalApiExceptionHandler {
    @ExceptionHandler(ReadUnavailableException.class)
    public ResponseEntity<LocalContractController.ErrorEnvelope> trendUnavailable() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
            LocalContractController.ErrorEnvelope.of("TREND_UNAVAILABLE", "Trend periods could not be loaded"));
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<LocalContractController.ErrorEnvelope> invalidPage(Exception ignored) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            LocalContractController.ErrorEnvelope.of("INVALID_PAGE", "Invalid pagination parameters"));
    }
}
