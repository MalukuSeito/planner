package org.gdakon.dispatch.domain;

public record Name(String value) {
  public static final Name UNNAMED = new Name("");
  public Name(String value) {
    this.value = value != null ? value : "";
  }
}
