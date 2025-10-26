package org.gdakon.dispatch.domain;

public record Description(String value) {
  public static final Description EMPTY = new Description("");
  public Description(String value) {
    this.value = value != null ? value : "";
  }
}
