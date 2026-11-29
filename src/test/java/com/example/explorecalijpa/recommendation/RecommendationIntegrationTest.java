package com.example.explorecalijpa.recommendation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.example.explorecalijpa.model.Difficulty;
import com.example.explorecalijpa.model.Region;
import com.example.explorecalijpa.model.Tour;
import com.example.explorecalijpa.model.TourRating;
import com.example.explorecalijpa.repo.TourRatingRepository;
import com.example.explorecalijpa.repo.TourRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RecommendationIntegrationTest {
  @Autowired
  private TourRepository tours;

  @Autowired
  private TourRatingRepository ratings;

  @Autowired
  private RecommendationService service;

  @Autowired
  private MockMvc mvc;

  @AfterEach
  void clearCache() {
    service.evictAll();
  }

  @Test
  void ranksByAverageThenCountThenTitleAndExcludesRatedToursBeforeLimiting() {
    Tour alpha = saveTour("Alpine Hike");
    Tour beta = saveTour("Bay Kayak");
    Tour lowerAverage = saveTour("Cliff Walk");
    saveTour("Unrated Tour");
    ratings.saveAllAndFlush(List.of(new TourRating(alpha, 100, 5), new TourRating(alpha, 700, 5),
        new TourRating(beta, 700, 5), new TourRating(beta, 701, 5),
        new TourRating(lowerAverage, 700, 4), new TourRating(lowerAverage, 701, 4),
        new TourRating(lowerAverage, 702, 4)));

    assertThat(service.recommendTopN(3)).containsExactly(
        new TourRecommendation(alpha.getId(), "Alpine Hike", 5.0, 2L),
        new TourRecommendation(beta.getId(), "Bay Kayak", 5.0, 2L),
        new TourRecommendation(2, tours.findById(2).orElseThrow().getTitle(), 5.0, 1L));
    assertThat(service.recommendForCustomer(100, 1)).containsExactly(
        new TourRecommendation(beta.getId(), "Bay Kayak", 5.0, 2L));
    assertThat(service.recommendForCustomer(100, 100)).extracting(TourRecommendation::tourId)
        .containsExactly(beta.getId(), 1, lowerAverage.getId());

    for (Tour tour : List.of(alpha, beta, lowerAverage, tours.findById(1).orElseThrow(),
        tours.findById(2).orElseThrow())) {
      ratings.save(new TourRating(tour, 999, 5));
    }
    assertThat(service.recommendForCustomer(999, 5)).isEmpty();
  }

  @Test
  void clearingTheCacheRefreshesBothRecommendationLists() throws Exception {
    Tour tour = saveTour("Desert Hike");
    ratings.saveAndFlush(new TourRating(tour, 700, 5));
    assertThat(service.recommendTopN(100)).extracting(TourRecommendation::tourId).contains(tour.getId());
    assertThat(service.recommendForCustomer(100, 100)).extracting(TourRecommendation::tourId)
        .contains(tour.getId());

    ratings.saveAndFlush(new TourRating(tour, 100, 1));
    assertThat(service.recommendTopN(100)).contains(new TourRecommendation(tour.getId(), "Desert Hike", 5.0, 1L));
    assertThat(service.recommendForCustomer(100, 100)).extracting(TourRecommendation::tourId)
        .contains(tour.getId());
    assertThat(service.recommendForCustomer(701, 100))
        .contains(new TourRecommendation(tour.getId(), "Desert Hike", 3.0, 2L));

    mvc.perform(delete("/recommendations/cache")).andExpect(status().isNoContent());

    assertThat(service.recommendTopN(100)).contains(new TourRecommendation(tour.getId(), "Desert Hike", 3.0, 2L));
    assertThat(service.recommendForCustomer(100, 100)).extracting(TourRecommendation::tourId)
        .doesNotContain(tour.getId());
  }

  private Tour saveTour(String title) {
    var tourPackage = tours.findById(1).orElseThrow().getTourPackage();
    return tours.save(new Tour(title, "A day tour", "A guided hike", 100, "1 day", "Bring water", null,
        tourPackage, Difficulty.Easy, Region.Central_Coast));
  }
}
