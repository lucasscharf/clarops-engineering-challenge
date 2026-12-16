-- ============================================================
-- Clarops Challenge — Initial Schema
-- Distributed event tracking, TTL expiration, and operational
-- flow analysis.
-- Idempotent — safe to re-execute.
-- UUIDs must be provided by the application layer.
-- ============================================================
CREATE
  SCHEMA IF NOT EXISTS clarops_challenge_schema;
SET
search_path TO clarops_challenge_schema;

-- -------------------------
-- health
-- Single-row table used by the health endpoint.
-- -------------------------
CREATE
  TABLE
    IF NOT EXISTS health(
      id BIGSERIAL PRIMARY KEY,
      message VARCHAR(255) NOT NULL
    );

INSERT
  INTO
    health(message) SELECT
      'clarops sr engineer challenge'
    WHERE
      NOT EXISTS(
        SELECT
          1
        FROM
          health
      );

-- -------------------------
-- trace_state
-- One row per trace with its most recent state; the event history is not
-- stored (see Decisions in README.md).
-- status: S = STARTED, W = WAITING_OTHER_EVENT, E = TTL_EXPIRED_FOR_EVENT,
-- C = COMPLETED; mapped to a Java enum.
-- A deadline only makes sense for a named expected event (answer 11).
-- -------------------------
CREATE
  TABLE
    IF NOT EXISTS trace_state(
      trace_id VARCHAR(255) PRIMARY KEY,
      last_event_name VARCHAR(255) NOT NULL,
      success BOOLEAN NOT NULL,
      occurred_at TIMESTAMPTZ NOT NULL,
      status CHAR(1) NOT NULL,
      next_expected_event VARCHAR(255),
      next_expected_before TIMESTAMPTZ,
      events_received BIGINT NOT NULL DEFAULT 0,
      CONSTRAINT trace_state_status_check CHECK(
        status IN(
          'S',
          'W',
          'E',
          'C'
        )
      ),
      CONSTRAINT trace_state_events_received_check CHECK(
        events_received >= 0
      ),
      CONSTRAINT trace_state_deadline_needs_event_check CHECK(
        next_expected_before IS NULL
        OR next_expected_event IS NOT NULL
      ),
      CONSTRAINT trace_state_waiting_needs_event_check CHECK(
        status <> 'W'
        OR next_expected_event IS NOT NULL
      )
    );
