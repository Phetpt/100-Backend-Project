package com.pongpat.todoapi.error;

import org.jspecify.annotations.Nullable;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.pongpat.todoapi.todo.TodoNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(TodoNotFoundException.class)
    public ProblemDetail handleTodoNotFound(TodoNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage());
        problem.setProperty("code", "TODO_NOT_FOUND");
        return problem;
    }

    private record FieldViolation(
            String field,
            String message) {
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        var errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new FieldViolation(error.getField(), error.getDefaultMessage()))
                .toList();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                status,
                "One or more request fields are invalid.");

        problem.setProperty("code", "VALIDATION_FAILED");
        problem.setProperty("errors", errors);

        return handleExceptionInternal(
                ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        if (!(ex instanceof MethodArgumentTypeMismatchException arg)) {
            return super.handleTypeMismatch(ex, headers, status, request);
        }

        String message = switch (arg.getName()) {
            case "id", "after", "limit" ->
                "Must be a valid integer within the supported range.";
            default -> "Invalid parameter format.";
        };

        var problem = ProblemDetail.forStatusAndDetail(
                status, "Invalid parameter format.");

        problem.setProperty("code", "INVALID_PARAMETER_TYPE");

        problem.setProperty("errors", List.of(
                new FieldViolation(arg.getName(), message)));

        return handleExceptionInternal(
                ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        if (ex.isForReturnValue()) {
            return super.handleHandlerMethodValidationException(ex, headers, status, request);
        }
        var errors = new ArrayList<FieldViolation>();

        for (var result : ex.getParameterValidationResults()) {
            String name = result.getMethodParameter()
                    .getParameterName();

            for (var error : result.getResolvableErrors()) {
                errors.add(new FieldViolation(name, error.getDefaultMessage()));
            }
        }

        var problem = ProblemDetail.forStatusAndDetail(status, "One or more parameters are invalid.");

        problem.setProperty("code", "VALIDATION_FAILED");
        problem.setProperty("errors", errors);

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        var problem = ProblemDetail.forStatusAndDetail(status,
                "Provide a readable JSON body matching the expected structure.");

        problem.setProperty("code", "INVALID_REQUEST_BODY");

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleHttpMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        var problem = ProblemDetail.forStatusAndDetail(
                status,
                "The request Content-Type is not supported.");

        problem.setProperty("code", "UNSUPPORTED_MEDIA_TYPE");

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        var problem = ProblemDetail.forStatusAndDetail(
                status,
                "This HTTP method is not supported for this resource.");

        problem.setProperty("code", "METHOD_NOT_ALLOWED");

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex) {

        String errorId = UUID.randomUUID().toString();

        var frames = ex.getStackTrace();

        String origin = frames.length == 0
                ? "unknown"
                : frames[0].toString();

        log.error(
                "Unexpected error errorId={} type={} origin={}",
                errorId,
                ex.getClass().getName(),
                origin);

        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred.");

        problem.setProperty("code", "INTERNAL_SERVER_ERROR");
        problem.setProperty("errorId", errorId);

        return problem;
    }

}