package com.inhabas.api.web;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.inhabas.api.auth.domain.error.businessException.InvalidInputException;
import com.inhabas.api.domain.calendar.CalendarEventRepository.Summary;
import com.inhabas.api.domain.calendar.CalendarEventService;
import com.inhabas.api.domain.calendar.EventRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class CalendarEventController {

  private final CalendarEventService service;

  @Operation(summary = "행사 등록 (총무·회장단 이상)")
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Long create(@Valid @RequestBody EventRequest request) {
    return service.create(request);
  }

  @Operation(summary = "행사 전체 수정 (총무·회장단 이상)")
  @PutMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void update(@PathVariable("id") Long id, @Valid @RequestBody EventRequest request) {
    service.update(id, request);
  }

  @Operation(summary = "행사 삭제 (총무·회장단 이상)")
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("id") Long id) {
    service.delete(id);
  }

  @Operation(
      summary = "월별 행사 조회",
      description = "month(yyyy-MM) 또는 requestDay(yyyy-MM-dd). 생략 시 한국 시간 기준 이번 달")
  @SecurityRequirements
  @GetMapping
  public List<Summary> list(
      @RequestParam(value = "month", required = false) String month,
      @RequestParam(value = "requestDay", required = false) String requestDay) {
    if (month != null && requestDay != null) {
      throw new InvalidInputException();
    }
    YearMonth target;
    try {
      if (month != null) {
        target = YearMonth.parse(month);
      } else if (requestDay != null) {
        target = YearMonth.from(LocalDate.parse(requestDay));
      } else {
        target = YearMonth.now(ZoneId.of("Asia/Seoul"));
      }
    } catch (DateTimeParseException ex) {
      throw new InvalidInputException();
    }
    if (target.getYear() < 1000 || target.getYear() > 9999) {
      throw new InvalidInputException();
    }
    return service.list(target);
  }

  @Operation(summary = "행사 상세 조회")
  @SecurityRequirements
  @GetMapping("/{id}")
  public CalendarEventService.Detail detail(@PathVariable("id") Long id) {
    return service.detail(id);
  }
}
