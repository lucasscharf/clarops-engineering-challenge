package com.clara.challenge.trace;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class EventConflictException extends RuntimeException {

  public EventConflictException(String message) {
    super(message);
  }
}
