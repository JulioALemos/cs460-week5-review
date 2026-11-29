package com.example.explorecalijpa.recommendation;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.explorecalijpa.business.TourPackageService;
import com.example.explorecalijpa.business.TourService;

@WebMvcTest(RecommendationController.class)
class RecommendationControllerTest {
  @Autowired
  private MockMvc mvc;

  @MockBean
  private RecommendationService service;

  @MockBean
  private TourPackageService tourPackageService;

  @MockBean
  private TourService tourService;

  @Test
  void returnsTopRecommendationsWithTheExpectedFields() throws Exception {
    when(service.recommendTopN(2)).thenReturn(List.of(new TourRecommendation(8, "Redwood Hike", 4.8, 20L)));

    mvc.perform(get("/recommendations/top/2"))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            [{"tourId":8,"title":"Redwood Hike","averageScore":4.8,"reviewCount":20}]
            """, true));
  }

  @Test
  void returnsCustomerRecommendationsWithAnExplicitLimit() throws Exception {
    when(service.recommendForCustomer(100, 1))
        .thenReturn(List.of(new TourRecommendation(4, "Sunset Kayak", 5.0, 3L)));

    mvc.perform(get("/recommendations/customer/100").param("limit", "1"))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            [{"tourId":4,"title":"Sunset Kayak","averageScore":5.0,"reviewCount":3}]
            """, true));
  }

  @Test
  void defaultsToFiveAndReturnsAnEmptyArrayWhenNoToursRemain() throws Exception {
    when(service.recommendForCustomer(100, 5)).thenReturn(List.of());

    mvc.perform(get("/recommendations/customer/100"))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
    verify(service).recommendForCustomer(100, 5);
  }

  @ParameterizedTest
  @ValueSource(strings = {"/recommendations/top/0", "/recommendations/top/101",
      "/recommendations/customer/0", "/recommendations/customer/100?limit=0",
      "/recommendations/customer/100?limit=101"})
  void rejectsInvalidInputs(String path) throws Exception {
    mvc.perform(get(path)).andExpect(status().isBadRequest());
    verifyNoInteractions(service);
  }

  @Test
  void clearsCacheAndReturnsNoContent() throws Exception {
    mvc.perform(delete("/recommendations/cache"))
        .andExpect(status().isNoContent())
        .andExpect(content().string(""));
    verify(service).evictAll();
  }
}
