package org.gdakon.dispatch.domain;

import java.time.LocalTime;

public record Time(LocalTime value) {
  public Time(LocalTime value) {
    this.value = value != null ? value : LocalTime.MIDNIGHT;
  }
  public static Time from(String localTime) {
    return new Time(LocalTime.parse(localTime));
  }
}
