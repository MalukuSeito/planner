package org.gdakon.dispatch.domain;

import java.time.LocalDate;

public record Day(LocalDate value) {
  public Day(LocalDate value) {
    this.value = value != null ? value : LocalDate.ofEpochDay(0);
  }
  public static Day from(String localDate) {
    return new Day(LocalDate.parse(localDate));
  }
}
