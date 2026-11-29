package com.example.explorecalijpa.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.example.explorecalijpa.model.TourRating;
import com.example.explorecalijpa.recommendation.TourSummary;

/**
 * Tour Rating Repository Interface
 *
 * Created by Mary Ellen Bowman
 */
@RepositoryRestResource(exported = false)
public interface TourRatingRepository extends JpaRepository<TourRating, Integer>, CrudRepository<TourRating, Integer> {

  /**
   * Lookup all the TourRatings for a tour.
   *
   * @param tourId is the tour Identifier
   * @return a List of any found TourRatings
   */
  List<TourRating> findByTourId(Integer tourId);

  /**
   * Lookup a TourRating by the TourId and Customer Id
   * 
   * @param tourId
   * @param customerId
   * @return TourRating if found, null otherwise.
   */
  Optional<TourRating> findByTourIdAndCustomerId(Integer tourId, Integer customerId);

  @Query("""
      select tour.id as tourId, tour.title as title,
             avg(rating.score) as avgScore, count(rating.id) as reviewCount
      from TourRating rating join rating.tour tour
      group by tour.id, tour.title
      order by avg(rating.score) desc, count(rating.id) desc, tour.title asc, tour.id asc
      """)
  List<TourSummary> findTopTours(Pageable pageable);

  @Query("""
      select tour.id as tourId, tour.title as title,
             avg(rating.score) as avgScore, count(rating.id) as reviewCount
      from TourRating rating join rating.tour tour
      where not exists (
          select 1 from TourRating customerRating
          where customerRating.customerId = :customerId and customerRating.tour = tour
      )
      group by tour.id, tour.title
      order by avg(rating.score) desc, count(rating.id) desc, tour.title asc, tour.id asc
      """)
  List<TourSummary> findRecommendedForCustomer(@Param("customerId") int customerId, Pageable pageable);
}
