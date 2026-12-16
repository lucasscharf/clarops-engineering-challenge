package com.clara.challenge.trace;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TraceController {

  private final TraceService traceService;

  @PostMapping("/events")
  public TraceStatusResponse registerEvent(@Valid @RequestBody EventRequest event) {
    return traceService.registerEvent(event);
  }

  @GetMapping("/traces/{traceId}/status")
  public TraceStatusResponse getStatus(@PathVariable String traceId) {
    return traceService.getStatus(traceId);
  }
}
