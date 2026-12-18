package com.github.hwc2243.cms.model;

import java.util.stream.Stream;

public enum AssetStatus {
  DRAFT("DRAFT"),
  PUBLISHED("PUBLISHED"),
  ARCHIVED("ARCHIVED");

  private final String name;

  private AssetStatus(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static AssetStatus fromValue(String name) {
    return Stream.of(AssetStatus.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
