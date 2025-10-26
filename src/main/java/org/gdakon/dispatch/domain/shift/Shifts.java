package org.gdakon.dispatch.domain.shift;

import org.gdakon.dispatch.domain.Day;

import java.util.List;
import java.util.Optional;

public interface Shifts {
  List<Shift> view();
  Optional<Shift> find(ShiftId id);
  void save(Shift shift);
  void delete(ShiftId id);
  long shiftsOnDay(Day day);
}
