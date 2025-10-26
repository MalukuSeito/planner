package org.gdakon.dispatch.adapter.persistence;

import org.gdakon.dispatch.domain.Name;
import org.gdakon.dispatch.domain.location.Location;
import org.gdakon.dispatch.domain.location.LocationId;
import org.gdakon.dispatch.domain.location.Locations;
import org.gdakon.dispatch.domain.location.Position;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.Charset;

@Service
public class FileLocations extends AbstractFileRepository<Location, LocationId> implements Locations {

  public FileLocations(@Value("data.locations") String locationsFile) {
    super(locationsFile);
  }

  @Override
  protected Location map(String s) {
    String[] fields = s.split("\\s*:\\s*", 3);
    return new Location(LocationId.from(URLDecoder.decode(fields[0], Charset.defaultCharset())), new Name(URLDecoder.decode(fields[1], Charset.defaultCharset())), new Position(URLDecoder.decode(fields[2], Charset.defaultCharset())));
  }

  @Override
  protected String map(Location l) {
    return URLEncoder.encode(l.id().id().toString(), Charset.defaultCharset())+": "+URLEncoder.encode(l.name().value(), Charset.defaultCharset())+": "+URLEncoder.encode(l.position().value(), Charset.defaultCharset());
  }

  @Override
  protected LocationId id(final Location location) {
    return location.id();
  }

}
