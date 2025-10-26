package org.gdakon.dispatch.domain.location;

import java.util.List;
import java.util.Optional;

public interface Locations {
  List<Location> view();
  Optional<Location> find(LocationId id);
  void save(Location location);
  void delete(LocationId id);
}
