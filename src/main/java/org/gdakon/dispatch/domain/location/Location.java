package org.gdakon.dispatch.domain.location;

import org.gdakon.dispatch.domain.Name;

public record Location(LocationId id, Name name, Position position) {
  public static final Location NOWHERE = new Location(new LocationId(null), Name.UNNAMED, Position.UNKNOWN);
}
