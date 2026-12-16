package com.clara.challenge;

import com.clara.challenge.health.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class HealthController {

  private final HealthService healthService;

  // Keeps the documented /api/health path after the /api context path was removed.
  @GetMapping("/api/health")
  public String index() {
    return healthService.getMessage();
  }
}
