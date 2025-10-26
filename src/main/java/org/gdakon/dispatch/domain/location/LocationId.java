package org.gdakon.dispatch.domain.location;

import java.util.UUID;

public record LocationId(UUID id) {
  public static LocationId generate() {
    return new LocationId(UUID.randomUUID());
  }

  public static LocationId from(final String id) {
    if (id == null || id.isBlank()) return null;
    return new LocationId(UUID.fromString(id));
  }
}
