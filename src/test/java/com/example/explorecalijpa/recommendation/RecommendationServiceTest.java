package com.example.explorecalijpa.recommendation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import com.example.explorecalijpa.repo.TourRatingRepository;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {
  @Mock
  private TourRatingRepository repository;

  @InjectMocks
  private RecommendationService service;

  @Test
  void mapsTopToursInRepositoryOrder() {
    var first = new TourRecommendation(8, "Redwood Hike", 4.8, 20L);
    var second = new TourRecommendation(2, "Coastal Ride", 4.5, 30L);
    var page = PageRequest.of(0, 2);
    var summaries = List.of(summary(first), summary(second));
    when(repository.findTopTours(page)).thenReturn(summaries);

    assertThat(service.recommendTopN(2)).containsExactly(first, second);
    verify(repository).findTopTours(page);
  }

  @Test
  void mapsCustomerResultsAndPassesCustomerAndLimitToRepository() {
    var recommendation = new TourRecommendation(4, "Sunset Kayak", 5.0, 3L);
    var page = PageRequest.of(0, 1);
    var summaries = List.of(summary(recommendation));
    when(repository.findRecommendedForCustomer(100, page)).thenReturn(summaries);

    assertThat(service.recommendForCustomer(100, 1)).containsExactly(recommendation);
    verify(repository).findRecommendedForCustomer(100, page);
  }

  @Test
  void preservesEmptyResults() {
    var page = PageRequest.of(0, 100);
    when(repository.findTopTours(page)).thenReturn(List.of());
    when(repository.findRecommendedForCustomer(100, page)).thenReturn(List.of());

    assertThat(service.recommendTopN(100)).isEmpty();
    assertThat(service.recommendForCustomer(100, 100)).isEmpty();
  }

  private TourSummary summary(TourRecommendation recommendation) {
    TourSummary summary = mock(TourSummary.class);
    when(summary.getTourId()).thenReturn(recommendation.tourId());
    when(summary.getTitle()).thenReturn(recommendation.title());
    when(summary.getAvgScore()).thenReturn(recommendation.averageScore());
    when(summary.getReviewCount()).thenReturn(recommendation.reviewCount());
    return summary;
  }
}
