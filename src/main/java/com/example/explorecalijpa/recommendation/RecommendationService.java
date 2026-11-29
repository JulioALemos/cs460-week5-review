package com.example.explorecalijpa.recommendation;

import java.util.List;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.explorecalijpa.repo.TourRatingRepository;

@Service
@CacheConfig(cacheNames = "topTourRecs")
public class RecommendationService {
  private final TourRatingRepository repository;

  public RecommendationService(TourRatingRepository repository) {
    this.repository = repository;
  }

  @Cacheable(key = "'top:' + #limit")
  @Transactional(readOnly = true)
  public List<TourRecommendation> recommendTopN(int limit) {
    return toRecommendations(repository.findTopTours(PageRequest.of(0, limit)));
  }

  @Cacheable(key = "'customer:' + #customerId + ':' + #limit")
  @Transactional(readOnly = true)
  public List<TourRecommendation> recommendForCustomer(int customerId, int limit) {
    return toRecommendations(repository.findRecommendedForCustomer(customerId, PageRequest.of(0, limit)));
  }

  @Scheduled(fixedDelayString = "${recommendations.cache.clear-interval}",
      initialDelayString = "${recommendations.cache.clear-interval}")
  @CacheEvict(allEntries = true)
  public void evictAll() {
  }

  private List<TourRecommendation> toRecommendations(List<TourSummary> summaries) {
    return summaries.stream()
        .map(summary -> new TourRecommendation(
            summary.getTourId(), summary.getTitle(), summary.getAvgScore(), summary.getReviewCount()))
        .toList();
  }
}
