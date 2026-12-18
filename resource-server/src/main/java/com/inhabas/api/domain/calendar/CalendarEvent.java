package com.inhabas.api.domain.calendar;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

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

  private String location;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private EventCategory category;

  @Column(length = 4000)
  private String description;

  public CalendarEvent(
      String name,
      LocalDateTime startsAt,
      String location,
      EventCategory category,
      String description) {
    update(name, startsAt, location, category, description);
  }

  void update(
      String name,
      LocalDateTime startsAt,
      String location,
      EventCategory category,
      String description) {
    this.name = name;
    this.startsAt = startsAt;
    this.location = location;
    this.category = category;
    this.description = description;
  }
}
