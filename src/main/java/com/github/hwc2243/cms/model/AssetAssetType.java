package com.github.hwc2243.cms.model;

import java.util.stream.Stream;

public enum AssetAssetType {
  DOCUMENT("DOCUMENT"),
  YOUTUBE_VIDEO("YOUTUBE_VIDEO");

  private final String name;

  private AssetAssetType(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static AssetAssetType fromValue(String name) {
    return Stream.of(AssetAssetType.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
