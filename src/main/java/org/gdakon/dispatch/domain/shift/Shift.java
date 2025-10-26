package org.gdakon.dispatch.domain.shift;

import org.gdakon.dispatch.domain.Day;
import org.gdakon.dispatch.domain.Description;
import org.gdakon.dispatch.domain.Name;
import org.gdakon.dispatch.domain.Time;
import org.gdakon.dispatch.domain.location.Location;

public record Shift(ShiftId id, Name name, Description description, Day day, Time start, ShiftDuration duration, Location location) {

}
