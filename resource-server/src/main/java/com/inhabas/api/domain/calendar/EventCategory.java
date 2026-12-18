package com.inhabas.api.domain.calendar;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventCategory {
  STUDY("#2563EB"),
  PYTHON_LECTURE("#15803D"),
  ACADEMIC("#7E22CE"),
  SOCIAL("#C2410C"),
  ALPHA_BETA_TESTER("#BE185D"),
  OTHER("#475569");

  private final String color;
}
