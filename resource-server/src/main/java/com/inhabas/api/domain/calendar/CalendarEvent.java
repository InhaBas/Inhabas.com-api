package com.inhabas.api.domain.calendar;

import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.*;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.inhabas.api.auth.domain.error.businessException.InvalidInputException;

@Entity
@Table(name = "calendar_event", indexes = @Index(columnList = "starts_at, id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CalendarEvent {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(name = "starts_at", nullable = false)
  private LocalDateTime startsAt;

  @Column(name = "ends_at")
  private LocalDateTime endsAt;

  @Column(name = "all_day", nullable = false)
  private boolean allDay;

  private String location;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private EventCategory category;

  @Column(length = 4000)
  private String description;

  public CalendarEvent(EventRequest request) {
    update(request);
  }

  void update(EventRequest request) {
    LocalDateTime start = request.startsAt();
    LocalDateTime end = request.endsAt();
    if (request.allDay()) {
      if (!start.toLocalTime().equals(LocalTime.MIDNIGHT)
          || (end != null && !end.toLocalTime().equals(LocalTime.MIDNIGHT))) {
        throw new InvalidInputException();
      }
      if (end == null) {
        end = start.plusDays(1);
      }
    }
    if (end != null && !end.isAfter(start)) {
      throw new InvalidInputException();
    }
    this.name = request.name();
    this.startsAt = start;
    this.endsAt = end;
    this.allDay = request.allDay();
    this.location = request.location();
    this.category = request.category();
    this.description = request.description();
  }
}
