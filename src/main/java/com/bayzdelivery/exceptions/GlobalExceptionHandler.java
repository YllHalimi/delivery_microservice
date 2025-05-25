package com.bayzdelivery.exceptions;

import java.util.AbstractMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Component
public class GlobalExceptionHandler {

  private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(PersonException.class)
  public ResponseEntity<AbstractMap.SimpleEntry<String, String>> handlePersonException(PersonException exception) {
    LOG.error("Person error: ", exception);
    AbstractMap.SimpleEntry<String, String> response =
            new AbstractMap.SimpleEntry<>("message", exception.getMessage());
    return ResponseEntity.status(exception.getStatus()).body(response);
  }

  @ExceptionHandler(DeliveryException.class)
  public ResponseEntity<AbstractMap.SimpleEntry<String, String>> handleDeliveryException(DeliveryException exception) {
    LOG.error("Delivery error: ", exception);
    AbstractMap.SimpleEntry<String, String> response =
            new AbstractMap.SimpleEntry<>("message", exception.getMessage());
    return ResponseEntity.status(exception.getStatus()).body(response);
  }

  @ExceptionHandler(OrderException.class)
  public ResponseEntity<AbstractMap.SimpleEntry<String, String>> handleOrderException(OrderException exception) {
    LOG.error("Order error: ", exception);
    AbstractMap.SimpleEntry<String, String> response =
            new AbstractMap.SimpleEntry<>("message", exception.getMessage());
    return ResponseEntity.status(exception.getStatus()).body(response);
  }
  @ExceptionHandler
  public ResponseEntity<AbstractMap.SimpleEntry<String, String>> handle(Exception exception) {
    LOG.error("Request could not be processed: ", exception);
    AbstractMap.SimpleEntry<String, String> response =
        new AbstractMap.SimpleEntry<>("message", exception.getMessage());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }
}
