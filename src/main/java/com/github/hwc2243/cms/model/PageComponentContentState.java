package com.github.hwc2243.cms.model;

import java.util.stream.Stream;

public enum PageComponentContentState {
  DRAFT("DRAFT"),
  PUBLISHED("PUBLISHED");

  private final String name;

  private PageComponentContentState(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static PageComponentContentState fromValue(String name) {
    return Stream.of(PageComponentContentState.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
