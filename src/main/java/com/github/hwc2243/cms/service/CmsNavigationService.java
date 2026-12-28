package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.model.PageStatus;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CmsNavigationService {
  private final PageService pages;

  public CmsNavigationService(PageService pages) { this.pages = pages; }

  @Transactional(readOnly = true)
  public List<CmsNavigationItem> publishedTree() {
    Map<Long, List<PageDTO>> byParent = new HashMap<>();
    for (PageDTO page : pages.findByStatus(PageStatus.PUBLISHED)) {
      byParent.computeIfAbsent(page.getParentPageId(), ignored -> new ArrayList<>()).add(page);
    }
    return branch(null, "", byParent, new HashSet<>());
  }

  private List<CmsNavigationItem> branch(Long parentId, String prefix,
      Map<Long, List<PageDTO>> byParent, Set<Long> ancestors) {
    List<CmsNavigationItem> result = new ArrayList<>();
    for (PageDTO page : byParent.getOrDefault(parentId, List.of()).stream().sorted(PageOrder.DTO).toList()) {
      if (!ancestors.add(page.getId())) continue;
      String path = prefix + page.getSlug();
      result.add(new CmsNavigationItem(page.getId(), page.getTitle(), path,
          branch(page.getId(), path + "/", byParent, ancestors)));
      ancestors.remove(page.getId());
    }
    return List.copyOf(result);
  }
}
