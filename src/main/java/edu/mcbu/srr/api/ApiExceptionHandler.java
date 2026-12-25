package edu.mcbu.srr.api;

import edu.mcbu.srr.domain.ReservationConflictException;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * SRR-11: maps rejected reservation requests to 400 Bad Request with a JSON error body.
 * <p>
 * Missing fields, unreadable bodies and business rule violations are reported the same way,
 * except a conflict with another reservation of the same resource, which is 409 (SRR-35).
 * Messages are in Turkish and name the broken rule (NFR-4).
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleMissingFields(MethodArgumentNotValidException exception) {
        String fields = exception.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getField)
                .sorted()
                .collect(Collectors.joining(", "));
        return ApiError.of(HttpStatus.BAD_REQUEST, "Eksik alan: " + fields);
    }

    /** SRR-32: a missing request parameter, for example {@code userId} of a cancellation. */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleMissingParameter(MissingServletRequestParameterException exception) {
        return ApiError.of(HttpStatus.BAD_REQUEST, "Eksik alan: " + exception.getParameterName());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleUnreadableBody(HttpMessageNotReadableException exception) {
        return ApiError.of(HttpStatus.BAD_REQUEST, "İstek gövdesi eksik veya hatalı.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleRuleViolation(IllegalArgumentException exception) {
        return ApiError.of(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(ReservationConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleConflict(ReservationConflictException exception) {
        return ApiError.of(HttpStatus.CONFLICT, exception.getMessage());
    }

    /** JSON error body. */
    public record ApiError(int status, String error, String message) {

        static ApiError of(HttpStatus status, String message) {
            return new ApiError(status.value(), status.getReasonPhrase(), message);
        }
    }
}
