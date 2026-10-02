package ma.aboulhoda.campings.common.system.handler;

import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.common.system.exception.ConflictException;
import ma.aboulhoda.campings.common.system.exception.ForbiddenRequestException;
import ma.aboulhoda.campings.common.system.exception.InvalidArgumentsException;
import ma.aboulhoda.campings.common.system.exception.ResourceNotFoundException;
import ma.aboulhoda.campings.common.system.exception.ServiceUnavailableException;
import ma.aboulhoda.campings.common.system.exception.UnauthorizedException;
import ma.aboulhoda.campings.common.system.util.StatusCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(ResourceNotFoundException.class)
    public Result<Void> handleResourceNotFound(ResourceNotFoundException ex) {
        return new Result<>(false, StatusCode.NOT_FOUND, ex.getMessage());
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(ConflictException.class)
    public Result<Void> handleConflict(ConflictException ex) {
        return new Result<>(false, StatusCode.CONFLICT, ex.getMessage());
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(UnauthorizedException.class)
    public Result<Void> handleUnauthorized(UnauthorizedException ex) {
        return new Result<>(false, StatusCode.UNAUTHORIZED, ex.getMessage());
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(ForbiddenRequestException.class)
    public Result<Void> handleForbidden(ForbiddenRequestException ex) {
        return new Result<>(false, StatusCode.FORBIDDEN, ex.getMessage());
    }

    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    @ExceptionHandler(InvalidArgumentsException.class)
    public Result<Void> handleInvalidArguments(InvalidArgumentsException ex) {
        return new Result<>(false, StatusCode.INVALID_ARGUMENTS, ex.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Map<String, String>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field = error instanceof FieldError fieldError ? fieldError.getField() : error.getObjectName();
            errors.put(field, error.getDefaultMessage());
        });
        return new Result<>(false, StatusCode.BAD_REQUEST, "Provided arguments are invalid, see data for details", errors);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleNotReadable(HttpMessageNotReadableException ex) {
        return new Result<>(false, StatusCode.BAD_REQUEST, "The request body is missing or malformed.");
    }

    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<Void> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "The '" + ex.getName() + "' argument is invalid.";
        Class<?> requiredType = ex.getRequiredType();
        if (requiredType != null && requiredType.isEnum()) {
            message += " Expected one of " + Arrays.toString(requiredType.getEnumConstants()) + ".";
        }
        return new Result<>(false, StatusCode.INVALID_ARGUMENTS, message);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleMissingParameter(MissingServletRequestParameterException ex) {
        return new Result<>(false, StatusCode.BAD_REQUEST, "The '" + ex.getParameterName() + "' parameter is missing.");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MissingRequestHeaderException.class)
    public Result<Void> handleMissingHeader(MissingRequestHeaderException ex) {
        return new Result<>(false, StatusCode.BAD_REQUEST, "The '" + ex.getHeaderName() + "' header is missing.");
    }

    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    @ExceptionHandler(ServiceUnavailableException.class)
    public Result<Void> handleServiceUnavailable(ServiceUnavailableException ex) {
        return new Result<>(false, StatusCode.SERVICE_UNAVAILABLE, ex.getMessage());
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public Result<Void> handleGlobalException(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);
        return new Result<>(false, StatusCode.INTERNAL_SERVER_ERROR, "An unexpected error occurred. Please try again later.");
    }
}
