package com.clara.challenge.trace;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface TraceStateRepository extends JpaRepository<TraceState, String> {

  // SELECT ... FOR UPDATE on the trace row (answer 9).
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<TraceState> findForUpdateByTraceId(String traceId);
}
