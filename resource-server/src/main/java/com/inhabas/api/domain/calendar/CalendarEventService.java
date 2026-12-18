package com.inhabas.api.domain.calendar;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    CalendarEvent event =
        new CalendarEvent(
            request.name(),
            request.startsAt(),
            request.location(),
            request.category(),
            request.description());
    return repository.save(event).getId();
  }

  @Transactional
  public void update(Long id, EventRequest request) {
    findEvent(id)
        .update(
            request.name(),
            request.startsAt(),
            request.location(),
            request.category(),
            request.description());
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
    return new Detail(event.getStartsAt(), event.getLocation(), event.getDescription());
  }

  public record Detail(LocalDateTime startsAt, String location, String description) {}
}
