package com.inhabas.api.domain.calendar;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.inhabas.api.ApiApplication;
import com.inhabas.api.auth.domain.token.jwtUtils.JwtAuthenticationToken;
import com.inhabas.api.auth.domain.token.jwtUtils.JwtTokenUtil;
import com.inhabas.testAnnotation.CustomSpringBootTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@CustomSpringBootTest(classes = ApiApplication.class)
@Transactional
class CalendarEventIntegrationTest {

  @Autowired private MockMvc mvc;
  @Autowired private CalendarEventRepository repository;
  @MockitoBean private JwtTokenUtil tokens;

  private static final String BODY =
      """
      {"name":"study","startsAt":"2026-12-18T18:00:00","location":"Room A",
       "category":"STUDY","description":"Bring a laptop"}
      """;

  private String bearer(String role) {
    given(tokens.getAuthentication("calendar"))
        .willReturn(
            JwtAuthenticationToken.of(
                1L, "calendar", AuthorityUtils.createAuthorityList("ROLE_" + role)));
    return "Bearer calendar";
  }

  @ParameterizedTest
  @ValueSource(strings = {"SECRETARY", "EXECUTIVES", "VICE_CHIEF", "CHIEF", "ADMIN"})
  void managersCanWrite(String role) throws Exception {
    String auth = bearer(role);
    String id =
        mvc.perform(
                post("/events")
                    .header("Authorization", auth)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(BODY))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    String url = "/events/" + id;
    mvc.perform(
            put(url)
                .header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY.replace("Room A", "Room B")))
        .andExpect(status().isNoContent());
    mvc.perform(get(url)).andExpect(jsonPath("$.location").value("Room B"));
    mvc.perform(delete(url).header("Authorization", auth)).andExpect(status().isNoContent());
    mvc.perform(get(url)).andExpect(status().isNotFound());
  }

  @ParameterizedTest
  @ValueSource(strings = {"BASIC", "DEACTIVATED"})
  void membersWithoutManagementRoleCannotWrite(String role) throws Exception {
    String auth = bearer(role);
    String url = "/events/" + save("existing", LocalDateTime.now()).getId();
    for (var request : java.util.List.of(post("/events"), put(url), delete(url))) {
      mvc.perform(
              request
                  .header("Authorization", auth)
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(BODY))
          .andExpect(status().isForbidden());
    }
  }

  @Test
  void anonymousCannotWrite() throws Exception {
    for (var request : java.util.List.of(post("/events"), put("/events/1"), delete("/events/1"))) {
      mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(BODY))
          .andExpect(status().isForbidden());
    }
  }

  @Test
  void rejectsBlankNameAndMissingTargets() throws Exception {
    String auth = bearer("SECRETARY");
    mvc.perform(
            post("/events")
                .header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY.replace("study", " ")))
        .andExpect(status().isBadRequest());
    mvc.perform(
            put("/events/999999")
                .header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY))
        .andExpect(status().isNotFound());
    mvc.perform(delete("/events/999999").header("Authorization", auth))
        .andExpect(status().isNotFound());
  }

  private CalendarEvent save(String name, LocalDateTime time) {
    return repository.save(
        new CalendarEvent(
            new EventRequest(
                name, time, null, false, "Room A", EventCategory.STUDY, "Bring a laptop")));
  }

  private String period(String start, String end, boolean allDay) {
    return """
        {"name":"MT","category":"SOCIAL","startsAt":"%s","endsAt":%s,"allDay":%s}
        """
        .formatted(start, end == null ? "null" : "\"" + end + "\"", allDay);
  }

  @Test
  void intervalSpansYearAndCanBeChangedToOneAllDayEvent() throws Exception {
    String auth = bearer("EXECUTIVES");
    String id =
        mvc.perform(
                post("/events")
                    .header("Authorization", auth)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(period("2026-12-30T14:00:00", "2027-01-02T12:00:00", false)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    for (String month : new String[] {"2026-12", "2027-01"}) {
      mvc.perform(get("/events").param("month", month))
          .andExpect(jsonPath("$.length()").value(1))
          .andExpect(jsonPath("$[0].allDay").value(false))
          .andExpect(jsonPath("$[0].endsAt").value("2027-01-02T12:00:00"));
    }
    mvc.perform(
            put("/events/" + id)
                .header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON)
                .content(period("2026-12-31T00:00:00", null, true)))
        .andExpect(status().isNoContent());
    mvc.perform(get("/events/" + id))
        .andExpect(jsonPath("$.allDay").value(true))
        .andExpect(jsonPath("$.endsAt").value("2027-01-01T00:00:00"));
    mvc.perform(get("/events?month=2027-01")).andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  void allDayEventCoveringEntireMonthAppearsOnce() throws Exception {
    mvc.perform(
            post("/events")
                .header("Authorization", bearer("SECRETARY"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(period("2024-01-30T00:00:00", "2024-03-02T00:00:00", true)))
        .andExpect(status().isCreated());
    mvc.perform(get("/events?requestDay=2024-02-29"))
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].allDay").value(true))
        .andExpect(jsonPath("$[0].startsAt").value("2024-01-30T00:00:00"));
  }

  @Test
  void rejectsInvalidIntervals() throws Exception {
    String auth = bearer("SECRETARY");
    String midnight = "2026-12-18T00:00:00";
    String noon = "2026-12-18T12:00:00";
    for (String body :
        java.util.List.of(
            period(midnight, midnight, false),
            period(noon, midnight, false),
            period(noon, null, true),
            period(midnight, noon, true))) {
      mvc.perform(
              post("/events")
                  .header("Authorization", auth)
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(body))
          .andExpect(status().isBadRequest());
    }
  }

  @Test
  void anonymousMonthlyListIncludesLeapDayAndExcludesAdjacentMonths() throws Exception {
    LocalDateTime start = LocalDateTime.of(2024, 2, 1, 0, 0);
    save("previous", start.minusSeconds(1));
    save("next", start.plusMonths(1));
    save("last", start.plusMonths(1).minusSeconds(1));
    CalendarEvent first = save("first", start);

    for (String url : new String[] {"/events?month=2024-02", "/events?requestDay=2024-02-29"}) {
      mvc.perform(get(url))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.length()").value(2))
          .andExpect(jsonPath("$[0].id").value(first.getId().intValue()))
          .andExpect(jsonPath("$[0].color").value("#2563EB"))
          .andExpect(jsonPath("$[0].description").doesNotExist())
          .andExpect(jsonPath("$[1].name").value("last"));
    }
  }

  @Test
  void defaultsToSeoulMonthAndAllowsAnonymousDetail() throws Exception {
    CalendarEvent event =
        save("today", YearMonth.now(ZoneId.of("Asia/Seoul")).atDay(1).atStartOfDay());
    mvc.perform(get("/events"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("today"));
    mvc.perform(get("/events/{id}", event.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("today"))
        .andExpect(jsonPath("$.category").value("STUDY"))
        .andExpect(jsonPath("$.startsAt").exists())
        .andExpect(jsonPath("$.location").value("Room A"))
        .andExpect(jsonPath("$.description").value("Bring a laptop"));
  }

  @Test
  void rejectsBadDatesAndMissingEvents() throws Exception {
    mvc.perform(get("/events?month=2024-13")).andExpect(status().isBadRequest());
    mvc.perform(get("/events?requestDay=2023-02-29")).andExpect(status().isBadRequest());
    mvc.perform(get("/events?month=2024-02&requestDay=2024-02-01"))
        .andExpect(status().isBadRequest());
    mvc.perform(get("/events/999999")).andExpect(status().isNotFound());
  }
}
