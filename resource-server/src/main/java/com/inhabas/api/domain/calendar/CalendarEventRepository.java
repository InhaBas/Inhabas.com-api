package com.inhabas.api.domain.calendar;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CalendarEventRepository extends JpaRepository<CalendarEvent, Long> {

  @Query(
      """
      select e.id as id, e.name as name, e.startsAt as startsAt,
             e.location as location, e.category as category
      from CalendarEvent e
      where e.startsAt >= :start and e.startsAt < :end
      order by e.startsAt, e.id
      """)
  List<Summary> findInMonth(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

  interface Summary {
    Long getId();

    String getName();

    LocalDateTime getStartsAt();

    String getLocation();

    EventCategory getCategory();

    default String getColor() {
      return getCategory().getColor();
    }
  }
}
