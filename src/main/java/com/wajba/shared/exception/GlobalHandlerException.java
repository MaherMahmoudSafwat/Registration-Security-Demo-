package com.wajba.shared.exception;

import com.wajba.shared.dto.FieldErrorDto;
import com.wajba.shared.dto.ErrorResponseDto;
import com.wajba.shared.dto.ValidationErrorResponseDto;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Comparator;
import java.util.List;

@RestControllerAdvice
public class GlobalHandlerException
{
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public ValidationErrorResponseDto methodArgumentNotFoundException(MethodArgumentNotValidException ex)
    {
        List<FieldErrorDto> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(
                        fieldError -> FieldErrorDto.builder()
                        .field(fieldError.getField())
                        .message(fieldError.getDefaultMessage())
                        .build()
                )
                .sorted(Comparator.comparing(FieldErrorDto::field).thenComparing(FieldErrorDto::message))
                .toList();

        return ValidationErrorResponseDto.builder()
                .errorCode((short) HttpStatus.BAD_REQUEST.value())
                .message("The request has invalid fields, please correct them and try again.")
                .errors(errors)
                .build();
    }

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public ErrorResponseDto validationException(ValidationException ex)
    {
        return ErrorResponseDto.builder()
                .message(ex.getMessage())
                .errorCode((short)HttpStatus.BAD_REQUEST.value())
                .build();
    }

    @ExceptionHandler(DuplicateResourceException.class)
    @ResponseStatus(value = HttpStatus.CONFLICT)
    public ErrorResponseDto duplicateResourceException(DuplicateResourceException ex)
    {
        return ErrorResponseDto.builder()
                .message(ex.getMessage())
                .errorCode((short)HttpStatus.CONFLICT.value())
                .build();
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(value = HttpStatus.NOT_FOUND)
    public ErrorResponseDto resourceNotFoundException(ResourceNotFoundException ex)
    {
        return ErrorResponseDto.builder()
                .message(ex.getMessage())
                .errorCode((short)HttpStatus.NOT_FOUND.value())
                .build();
    }

    @ExceptionHandler(RateLimiterExceededException.class)
    @ResponseStatus(value = HttpStatus.TOO_MANY_REQUESTS)
    public ErrorResponseDto rateLimiterExceededException(RateLimiterExceededException ex)
    {
        return ErrorResponseDto.builder()
                .message(ex.getMessage())
                .errorCode((short) HttpStatus.TOO_MANY_REQUESTS.value())
                .build();
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(value = HttpStatus.CONFLICT)
    public ErrorResponseDto dataIntegrityViolationException(DataIntegrityViolationException ex)
    {
        return ErrorResponseDto.builder()
                .message("The email or username already exists.")
                .errorCode((short) HttpStatus.CONFLICT.value())
                .build();
    }

    @ExceptionHandler(OtpDeliveryException.class)
    @ResponseStatus(value = HttpStatus.BAD_GATEWAY)
    public ErrorResponseDto otpDeliveryException(OtpDeliveryException ex)
    {
        return ErrorResponseDto.builder()
                .message(ex.getMessage())
                .errorCode((short) HttpStatus.BAD_GATEWAY.value())
                .build();
    }

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(value = HttpStatus.UNAUTHORIZED)
    public ErrorResponseDto badCredentialsException(Exception ex)
    {
        return ErrorResponseDto.builder()
                .message(ex.getMessage())
                .errorCode((short) HttpStatus.UNAUTHORIZED.value())
                .build();
    }

    @ExceptionHandler(AccountNotVerifiedException.class)
    @ResponseStatus(value = HttpStatus.UNAUTHORIZED)
    public ErrorResponseDto accountNotVerifiedException(Exception ex)
    {
        return ErrorResponseDto.builder()
                .message(ex.getMessage())
                .errorCode((short) HttpStatus.UNAUTHORIZED.value())
                .build();
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(value = HttpStatus.FORBIDDEN)
    public ErrorResponseDto accessDeniedException(Exception ex)
    {
        return ErrorResponseDto.builder()
                .message("You do not have permission to do this.")
                .errorCode((short) HttpStatus.FORBIDDEN.value())
                .build();
    }
}
