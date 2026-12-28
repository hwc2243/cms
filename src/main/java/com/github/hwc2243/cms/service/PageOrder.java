package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.entity.PageEntity;
import java.util.Comparator;

public final class PageOrder {
  private PageOrder() {}
  public static final Comparator<PageDTO> DTO = Comparator
      .comparing(PageDTO::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder()))
      .thenComparing(PageDTO::getTitle, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
      .thenComparing(PageDTO::getId);
  public static final Comparator<PageEntity> ENTITY = Comparator
      .comparing(PageEntity::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder()))
      .thenComparing(PageEntity::getTitle, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
      .thenComparing(PageEntity::getId);
}
