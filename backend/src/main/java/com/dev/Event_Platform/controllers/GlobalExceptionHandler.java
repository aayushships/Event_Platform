package com.dev.Event_Platform.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.dev.Event_Platform.domain.dtos.ErrorDto;
import com.dev.Event_Platform.exceptions.EventNotFoundException;
import com.dev.Event_Platform.exceptions.EventUpdateException;
import com.dev.Event_Platform.exceptions.QrCodeGenerationException;
import com.dev.Event_Platform.exceptions.QrCodeNotFoundException;
import com.dev.Event_Platform.exceptions.TicketNotFoundException;
import com.dev.Event_Platform.exceptions.TicketTypeNotFoundException;
import com.dev.Event_Platform.exceptions.UserNotFoundException;
import com.dev.Event_Platform.exceptions.TicketSoldOutException;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

      @ExceptionHandler(QrCodeNotFoundException.class)
  public ResponseEntity<ErrorDto> handleQrCodeNotFoundException(QrCodeNotFoundException ex) {
    log.error("Caught QrCodeNotFoundException", ex);
    ErrorDto errorDto = new ErrorDto();
    errorDto.setError("Qr Code Not Found");
    return new ResponseEntity<>(errorDto, HttpStatus.BAD_REQUEST);
  }
  @ExceptionHandler(TicketSoldOutException.class)
public ResponseEntity<ErrorDto> handleTicketSoldOutException(TicketSoldOutException ex) {
    log.warn("Caught TicketSoldOutException", ex);
    ErrorDto errorDto = new ErrorDto();
    errorDto.setError("Tickets are sold out");
    return new ResponseEntity<>(errorDto, HttpStatus.CONFLICT);
}

     @ExceptionHandler(QrCodeGenerationException.class)
  public ResponseEntity<ErrorDto> handleQrCodeGenerationException(QrCodeGenerationException ex) {
    log.error("Caught QrCodeGenerationException", ex);
    ErrorDto errorDto = new ErrorDto();
    errorDto.setError("Unable to generate QR Code");
    return new ResponseEntity<>(errorDto, HttpStatus.INTERNAL_SERVER_ERROR);
  }


    @ExceptionHandler(EventUpdateException.class)
    public ResponseEntity<ErrorDto> handleEventUpdateException(EventUpdateException ex){
        log.error("EventUpdateException",ex);
        ErrorDto errorDto =  new ErrorDto();
        errorDto.setError("Unable to update event");
        return new ResponseEntity<>(errorDto,HttpStatus.BAD_REQUEST);

    }

    @ExceptionHandler(TicketTypeNotFoundException.class)
    public ResponseEntity<ErrorDto> handleTicketTypeNotFoundException(TicketTypeNotFoundException ex){
        log.error("TicketTypeNotFoundException",ex);
        ErrorDto errorDto =  new ErrorDto();
        errorDto.setError("Ticket Not Found Exception");
        return new ResponseEntity<>(errorDto,HttpStatus.BAD_REQUEST);

    }
    @ExceptionHandler(TicketNotFoundException.class)
    public ResponseEntity<ErrorDto> handleTicketNotFoundException(
        TicketNotFoundException ex) {
        ErrorDto errorDto = new ErrorDto();
        errorDto.setError("Ticket not found");
        return new ResponseEntity<>(errorDto, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(EventNotFoundException.class)
    public ResponseEntity<ErrorDto> handleEventNotFoundException(EventNotFoundException ex){
        log.error("EventNotFoundException",ex);
        ErrorDto errorDto =  new ErrorDto();
        errorDto.setError("Event Not Found Exception");
        return new ResponseEntity<>(errorDto,HttpStatus.BAD_REQUEST);

    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorDto> handleUserNotFoundException(UserNotFoundException ex){
        log.error("UserNotFoundException",ex);
        ErrorDto errorDto =  new ErrorDto();
        errorDto.setError("UserNotFoundException");
        return new ResponseEntity<>(errorDto,HttpStatus.BAD_REQUEST);

    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleMethodArgumentNotValidException(
        MethodArgumentNotValidException ex
    ){
        log.error("Caught MethodArgumentNotValidException",ex);
        ErrorDto errorDto =  new ErrorDto();

        BindingResult bindingResult = ex.getBindingResult();
        List<FieldError>fieldErrors=bindingResult.getFieldErrors();
        fieldErrors.stream()
        .findFirst()
        .map(fieldError->fieldError.getField()+": "+fieldError.getDefaultMessage())
        .orElse("Validation error occured");

        errorDto.setError("Validation error occurred");
        return new ResponseEntity<>(errorDto,HttpStatus.BAD_REQUEST);

    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorDto> handleConstraintViolation(
        ConstraintViolationException ex
    ){
        log.error("Caught ConstraintViolationException",ex);
        ErrorDto errorDto = new ErrorDto();
        String errorMessage = ex.getConstraintViolations()
        .stream()
        .findFirst()
        .map(violation->violation.getPropertyPath()+": "+violation.getMessage())
        .orElse("Constraint Violation Occurred");
        errorDto.setError(errorMessage);
        return new ResponseEntity<>(errorDto,HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleException(Exception ex){
        log.error("Caught exception",ex);
        ErrorDto errorDto = new ErrorDto();
        errorDto.setError("An unknown error occured");
        return new ResponseEntity<>(errorDto,HttpStatus.INTERNAL_SERVER_ERROR);
    }





}
