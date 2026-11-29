package com.example.explorecalijpa.recommendation;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("/recommendations")
@Validated
public class RecommendationController {
  private final RecommendationService service;

  public RecommendationController(RecommendationService service) {
    this.service = service;
  }

  @GetMapping("/top/{limit}")
  public List<TourRecommendation> top(@PathVariable @Min(1) @Max(100) int limit) {
    return service.recommendTopN(limit);
  }

  @GetMapping("/customer/{customerId}")
  public List<TourRecommendation> forCustomer(@PathVariable @Min(1) int customerId,
      @RequestParam(defaultValue = "5") @Min(1) @Max(100) int limit) {
    return service.recommendForCustomer(customerId, limit);
  }

  @DeleteMapping("/cache")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void clearCache() {
    service.evictAll();
  }
}
