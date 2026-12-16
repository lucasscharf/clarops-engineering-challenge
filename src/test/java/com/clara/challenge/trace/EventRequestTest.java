package com.clara.challenge.trace;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class EventRequestTest {

  private static final String EVENT_ID = "evt-001";
  private static final String TRACE_ID = "trace-123";
  private static final String EVENT_NAME = "APPLICATION_RECEIVED";
  private static final EventResult RESULT = EventResult.SUCCESS;
  private static final OffsetDateTime OCCURRED_AT = OffsetDateTime.parse("2026-06-15T10:00:00Z");
  private static final String NEXT_EVENT = "RULES_EVALUATED";
  private static final Long TTL_SECONDS = 120L;

  private static ValidatorFactory validatorFactory;
  private static Validator validator;

  @BeforeAll
  static void createValidator() {
    validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @AfterAll
  static void closeValidator() {
    validatorFactory.close();
  }

  // README "Request Body Contract": the example request is valid.
  @Test
  @DisplayName(
      "Given the request of the README example, when it is validated, then it has no violations")
  void shouldAcceptRequest_WhenItFollowsTheContract() {
    EventRequest event =
        new EventRequest(
            EVENT_ID,
            TRACE_ID,
            EVENT_NAME,
            RESULT,
            OCCURRED_AT,
            NEXT_EVENT,
            TTL_SECONDS,
            false,
            Map.of("country", "MX", "entityId", "company-123"));

    assertThat(validator.validate(event)).isEmpty();
  }

  // README "Field Description" and "Errors": a missing required field gets 400.
  @ParameterizedTest(name = "when {0} is missing")
  @MethodSource("requestsMissingARequiredField")
  @DisplayName(
      "Given a request, when a required field is missing, then it is rejected on that field")
  void shouldRejectRequest_WhenRequiredFieldIsMissing(String field, EventRequest event) {
    assertThat(violatedFields(event)).containsExactly(field);
  }

  static Stream<Arguments> requestsMissingARequiredField() {
    return Stream.of(
        Arguments.of(
            "eventId",
            request(null, TRACE_ID, EVENT_NAME, RESULT, OCCURRED_AT, NEXT_EVENT, TTL_SECONDS)),
        Arguments.of(
            "traceId",
            request(EVENT_ID, null, EVENT_NAME, RESULT, OCCURRED_AT, NEXT_EVENT, TTL_SECONDS)),
        Arguments.of(
            "eventName",
            request(EVENT_ID, TRACE_ID, null, RESULT, OCCURRED_AT, NEXT_EVENT, TTL_SECONDS)),
        Arguments.of(
            "result",
            request(EVENT_ID, TRACE_ID, EVENT_NAME, null, OCCURRED_AT, NEXT_EVENT, TTL_SECONDS)),
        Arguments.of(
            "occurredAt",
            request(EVENT_ID, TRACE_ID, EVENT_NAME, RESULT, null, NEXT_EVENT, TTL_SECONDS)));
  }

  // Decision "nextEventTtlSeconds must be positive".
  @ParameterizedTest(name = "when the TTL is {0}")
  @ValueSource(longs = {0, -1})
  @DisplayName(
      "Given a request with a next event, when the TTL is zero or negative, then it is rejected on"
          + " the TTL")
  void shouldRejectRequest_WhenTtlIsNotPositive(long ttlSeconds) {
    EventRequest event =
        request(EVENT_ID, TRACE_ID, EVENT_NAME, RESULT, OCCURRED_AT, NEXT_EVENT, ttlSeconds);

    assertThat(violatedFields(event)).containsExactly("nextEventTtlSeconds");
  }

  // Decision "nextEventTtlSeconds must be positive".
  @Test
  @DisplayName(
      "Given a request with a next event, when the TTL is one second, then it has no violations")
  void shouldAcceptRequest_WhenTtlIsOneSecond() {
    EventRequest event =
        request(EVENT_ID, TRACE_ID, EVENT_NAME, RESULT, OCCURRED_AT, NEXT_EVENT, 1L);

    assertThat(validator.validate(event)).isEmpty();
  }

  // Decision "A TTL without a next expected event is accepted".
  @Test
  @DisplayName("Given a request, when it has a TTL without a next event, then it has no violations")
  void shouldAcceptRequest_WhenTtlHasNoNextEvent() {
    EventRequest event =
        request(EVENT_ID, TRACE_ID, EVENT_NAME, RESULT, OCCURRED_AT, null, TTL_SECONDS);

    assertThat(validator.validate(event)).isEmpty();
  }

  // Decision "Text fields are limited to 255 characters".
  @ParameterizedTest(name = "when {0} has 255 characters")
  @ValueSource(strings = {"traceId", "eventName", "nextExpectedEvent"})
  @DisplayName("Given a request, when a text field has 255 characters, then it has no violations")
  void shouldAcceptRequest_WhenTextFieldHasTheMaximumLength(String field) {
    EventRequest event = requestWithText(field, "x".repeat(255));

    assertThat(validator.validate(event)).isEmpty();
  }

  // Decision "Text fields are limited to 255 characters".
  @ParameterizedTest(name = "when {0} has 256 characters")
  @ValueSource(strings = {"traceId", "eventName", "nextExpectedEvent"})
  @DisplayName(
      "Given a request, when a text field has 256 characters, then it is rejected on that field")
  void shouldRejectRequest_WhenTextFieldIsTooLong(String field) {
    EventRequest event = requestWithText(field, "x".repeat(256));

    assertThat(violatedFields(event)).containsExactly(field);
  }

  private static Set<String> violatedFields(EventRequest event) {
    Set<ConstraintViolation<EventRequest>> violations = validator.validate(event);
    return violations.stream()
        .map(violation -> violation.getPropertyPath().toString())
        .collect(Collectors.toSet());
  }

  private static EventRequest requestWithText(String field, String value) {
    return request(
        EVENT_ID,
        field.equals("traceId") ? value : TRACE_ID,
        field.equals("eventName") ? value : EVENT_NAME,
        RESULT,
        OCCURRED_AT,
        field.equals("nextExpectedEvent") ? value : NEXT_EVENT,
        TTL_SECONDS);
  }

  private static EventRequest request(
      String eventId,
      String traceId,
      String eventName,
      EventResult result,
      OffsetDateTime occurredAt,
      String nextExpectedEvent,
      Long nextEventTtlSeconds) {
    return new EventRequest(
        eventId,
        traceId,
        eventName,
        result,
        occurredAt,
        nextExpectedEvent,
        nextEventTtlSeconds,
        false,
        null);
  }
}
