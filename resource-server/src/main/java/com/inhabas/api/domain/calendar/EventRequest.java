package com.inhabas.api.domain.calendar;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EventRequest(
    @NotBlank @Size(max = 255) String name,
    @NotNull LocalDateTime startsAt,
    LocalDateTime endsAt,
    boolean allDay,
    @Size(max = 255) String location,
    @NotNull EventCategory category,
    @Size(max = 4000) String description) {}
