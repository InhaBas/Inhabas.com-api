package com.inhabas.api.domain.calendar;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.inhabas.api.auth.domain.error.businessException.NotFoundException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CalendarEventService {

  private final CalendarEventRepository repository;

  public List<CalendarEventRepository.Summary> list(YearMonth month) {
    LocalDateTime start = month.atDay(1).atStartOfDay();
    return repository.findInMonth(start, start.plusMonths(1));
  }

  @Transactional
  public Long create(EventRequest request) {
    return repository.save(new CalendarEvent(request)).getId();
  }

  @Transactional
  public void update(Long id, EventRequest request) {
    findEvent(id).update(request);
  }

  @Transactional
  public void delete(Long id) {
    repository.delete(findEvent(id));
  }

  private CalendarEvent findEvent(Long id) {
    return repository.findById(id).orElseThrow(NotFoundException::new);
  }

  public Detail detail(Long id) {
    CalendarEvent event = findEvent(id);
    return new Detail(
        event.getName(),
        event.getCategory(),
        event.getStartsAt(),
        event.getEndsAt(),
        event.isAllDay(),
        event.getLocation(),
        event.getDescription());
  }

  public record Detail(
      String name,
      EventCategory category,
      @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime startsAt,
      @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime endsAt,
      boolean allDay,
      String location,
      String description) {}
}
