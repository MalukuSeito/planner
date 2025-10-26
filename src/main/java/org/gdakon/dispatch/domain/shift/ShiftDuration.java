package org.gdakon.dispatch.domain.shift;

import java.math.BigDecimal;
import java.time.Duration;

import static java.math.RoundingMode.HALF_DOWN;

public record ShiftDuration(Duration value) {
  public static final ShiftDuration MIN = new ShiftDuration(Duration.ofMinutes(15));
  private static final BigDecimal HOUR = BigDecimal.valueOf(60);
  public ShiftDuration(Duration value) {
    this.value = clamp(value);
  }

  public static ShiftDuration from(String decimalHours) {
    return new ShiftDuration(Duration.ofMinutes(new BigDecimal(decimalHours).multiply(HOUR).setScale(0, HALF_DOWN).longValueExact()));
  }

  private static Duration clamp(final Duration value) {
    if (value == null || value.toMinutes() < 15) {
      return Duration.ofMinutes(15);
    }
    else if (value.toDays() >= 1) {
      return Duration.ofDays(1);
    }
    return value;
  }
}
