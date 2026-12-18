package com.github.hwc2243.cms.model;

import java.util.stream.Stream;

public enum PageStatus {
  DRAFT("DRAFT"),
  PUBLISHED("PUBLISHED"),
  ARCHIVED("ARCHIVED");

  private final String name;

  private PageStatus(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static PageStatus fromValue(String name) {
    return Stream.of(PageStatus.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
