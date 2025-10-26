package org.gdakon.dispatch.adapter.persistence;

import org.gdakon.dispatch.domain.Day;
import org.gdakon.dispatch.domain.Description;
import org.gdakon.dispatch.domain.Name;
import org.gdakon.dispatch.domain.Time;
import org.gdakon.dispatch.domain.location.Location;
import org.gdakon.dispatch.domain.location.LocationId;
import org.gdakon.dispatch.domain.location.Locations;
import org.gdakon.dispatch.domain.shift.Shift;
import org.gdakon.dispatch.domain.shift.ShiftDuration;
import org.gdakon.dispatch.domain.shift.ShiftId;
import org.gdakon.dispatch.domain.shift.Shifts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.function.Predicate;

@Service
public class FileShifts extends AbstractFileRepository<Shift, ShiftId> implements Shifts {

  private final Locations locations;

  public FileShifts(@Value("data.shifts") String shiftFile, Locations locations) {
    super(shiftFile);
    this.locations = locations;
  }

  @Override
  protected Shift map(String s) {
    String[] fields = s.split("\\s*:\\s*", 7);
    return new Shift(
      ShiftId.from(URLDecoder.decode(fields[0], Charset.defaultCharset())),
      new Name(URLDecoder.decode(fields[1], Charset.defaultCharset())),
      new Description(URLDecoder.decode(fields[2], Charset.defaultCharset())),
      new Day(LocalDate.parse(URLDecoder.decode(fields[3], Charset.defaultCharset()))),
      new Time(LocalTime.parse(URLDecoder.decode(fields[4], Charset.defaultCharset()))),
      new ShiftDuration(Duration.ofMinutes(Long.parseLong(fields[5]))),
      Optional.ofNullable(URLDecoder.decode(fields[6], Charset.defaultCharset())).filter(Predicate.not(String::isBlank)).map(LocationId::from).flatMap(locations::find).orElse(Location.NOWHERE));
  }

  @Override
  protected String map(Shift s) {
    return URLEncoder.encode(s.id().id().toString(), Charset.defaultCharset())
      + ": " + URLEncoder.encode(s.name().value(), Charset.defaultCharset())
      + ": " + URLEncoder.encode(s.description().value(), Charset.defaultCharset())
      + ": " + URLEncoder.encode(s.day().value().toString(), Charset.defaultCharset())
      + ": " + URLEncoder.encode(s.start().value().toString(), Charset.defaultCharset())
      + ": " + s.duration().value().toMinutes()
      + ": " + (s.location().id().id() != null ? URLEncoder.encode(s.location().id().id().toString(), Charset.defaultCharset()) : "");
  }

  @Override
  protected ShiftId id(final Shift shift) {
    return shift.id();
  }

  @Override
  public long shiftsOnDay(final Day day) {
    load();
    return cache.stream().filter(s->s.day().equals(day)).count();
  }
}
