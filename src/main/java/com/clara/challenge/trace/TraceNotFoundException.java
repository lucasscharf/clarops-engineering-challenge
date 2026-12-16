package com.clara.challenge.trace;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class TraceNotFoundException extends RuntimeException {

  public TraceNotFoundException(String traceId) {
    super("Trace not found: " + traceId);
  }
}
