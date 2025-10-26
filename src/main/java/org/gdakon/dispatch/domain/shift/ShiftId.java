package org.gdakon.dispatch.domain.shift;

import java.util.UUID;

public record ShiftId(UUID id) {
  public static ShiftId generate() {
    return new ShiftId(UUID.randomUUID());
  }

  public static ShiftId from(final String id) {
    return new ShiftId(UUID.fromString(id));
  }
}
