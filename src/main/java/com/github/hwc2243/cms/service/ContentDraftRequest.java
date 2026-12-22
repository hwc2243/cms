package com.github.hwc2243.cms.service;

import java.util.List;

public record ContentDraftRequest(
    String slug,
    String title,
    String summary,
    List<PageComponentInput> components,
    Long parentPageId
) {
  public ContentDraftRequest(
      String slug,
      String title,
      String summary,
      List<PageComponentInput> components) {
    this(slug, title, summary, components, null);
  }
}
