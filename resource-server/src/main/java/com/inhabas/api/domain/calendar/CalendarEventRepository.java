package com.inhabas.api.domain.calendar;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.fasterxml.jackson.annotation.JsonFormat;

public interface CalendarEventRepository extends JpaRepository<CalendarEvent, Long> {

  @Query(
      """
      select e.id as id, e.name as name, e.startsAt as startsAt,
             e.endsAt as endsAt, e.allDay as allDay,
             e.location as location, e.category as category
      from CalendarEvent e
      where e.startsAt < :end
        and (e.endsAt > :start or (e.endsAt is null and e.startsAt >= :start))
      order by e.startsAt, e.id
      """)
  List<Summary> findInMonth(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

  interface Summary {
    Long getId();

    String getName();

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    LocalDateTime getStartsAt();

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    LocalDateTime getEndsAt();

    boolean getAllDay();

    String getLocation();

    EventCategory getCategory();

    default String getColor() {
      return getCategory().getColor();
    }
  }
}
