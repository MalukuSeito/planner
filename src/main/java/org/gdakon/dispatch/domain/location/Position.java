package org.gdakon.dispatch.domain.location;

public record Position(String value) {
  public static final Position UNKNOWN = new Position("");
  public Position(String value) {
    this.value = value != null ? value : "";
  }
}
