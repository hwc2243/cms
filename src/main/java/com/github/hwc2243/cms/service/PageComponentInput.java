package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.model.PageComponentBlockType;
import java.util.List;

public record PageComponentInput(
    Integer sortOrder,
    PageComponentBlockType blockType,
    String heading,
    String body,
    Long primaryAssetId,
    List<Long> secondaryAssetIds,
    String metadataJson,
    Boolean visible,
    Long contentComponentId
) {

  public PageComponentInput(
      Integer sortOrder,
      PageComponentBlockType blockType,
      String heading,
      String body,
      Long primaryAssetId,
      List<Long> secondaryAssetIds,
      String metadataJson,
      Boolean visible) {
    this(sortOrder, blockType, heading, body, primaryAssetId, secondaryAssetIds,
        metadataJson, visible, null);
  }
}
