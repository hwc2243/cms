package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.persistence.PagePersistence;
import com.github.hwc2243.cms.persistence.PageNavigationPersistence;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PageOrderingService {
  private final PageService pages;
  private final PagePersistence persistence;
  private final TenantDiscriminator tenant;
  private final PageNavigationPersistence navigation;

  public PageOrderingService(PageService pages, PagePersistence persistence, TenantDiscriminator tenant,
      PageNavigationPersistence navigation) {
    this.pages = pages;
    this.persistence = persistence;
    this.tenant = tenant;
    this.navigation = navigation;
  }

  public record Group(Long parentId, String title, List<PageDTO> pages) {}

  @Transactional(readOnly = true)
  public List<Group> groups() throws ServiceException {
    List<PageDTO> all = pages.findAll();
    List<Group> result = new ArrayList<>();
    result.add(new Group(null, "Root pages", siblings(all, null)));
    for (PageDTO parent : all.stream().sorted(Comparator
        .comparing(PageDTO::getTitle, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
        .thenComparing(PageDTO::getId)).toList()) {
      List<PageDTO> children = siblings(all, parent.getId());
      if (!children.isEmpty()) result.add(new Group(parent.getId(),
          "Subpages of " + parent.getTitle() + " (" + parent.getSlug() + ", ID " + parent.getId() + ")", children));
    }
    return result;
  }

  private List<PageDTO> siblings(List<PageDTO> all, Long parentId) {
    return all.stream().filter(page -> Objects.equals(page.getParentPageId(), parentId)).sorted(PageOrder.DTO).toList();
  }

  @Transactional(rollbackFor = Exception.class)
  public void move(Long pageId, String direction, String actor) throws ServiceException {
    if (!"up".equals(direction) && !"down".equals(direction)) {
      throw new ServiceException("Invalid movement direction");
    }
    List<PageEntity> all = navigation.lockNavigationPages(tenant.getOrganizationId());
    PageEntity selected = all.stream().filter(page -> page.getId().equals(pageId)).findFirst()
        .orElseThrow(() -> new ServiceException("Page not found"));
    Long parentId = parentId(selected);
    List<PageEntity> siblings = new ArrayList<>(all.stream()
        .filter(page -> Objects.equals(parentId(page), parentId)).sorted(PageOrder.ENTITY).toList());
    int index = siblings.indexOf(selected);
    int other = index + (direction.equals("up") ? -1 : 1);
    if (other < 0 || other >= siblings.size()) return;
    java.util.Collections.swap(siblings, index, other);
    for (int position = 0; position < siblings.size(); position++) {
      PageEntity page = siblings.get(position);
      if (!Objects.equals(page.getSortOrder(), position)) {
        page.setSortOrder(position);
        page.setUpdatedAt(LocalDateTime.now());
        page.setUpdatedBy(actor);
      }
    }
    persistence.saveAll(siblings);
  }

  /** Initializes only unassigned positions for the active tenant; safe to rerun. */
  @Transactional(rollbackFor = Exception.class)
  public void backfillCurrentTenant() {
    Map<Long, List<PageEntity>> byParent = new HashMap<>();
    for (PageEntity page : navigation.lockNavigationPages(tenant.getOrganizationId())) {
      byParent.computeIfAbsent(parentId(page), ignored -> new ArrayList<>()).add(page);
    }
    for (List<PageEntity> siblings : byParent.values()) {
      int next = siblings.stream().map(PageEntity::getSortOrder).filter(Objects::nonNull)
          .max(Integer::compareTo).orElse(-1) + 1;
      for (PageEntity page : siblings.stream().sorted(Comparator.comparing(PageEntity::getId)).toList()) {
        if (page.getSortOrder() == null) page.setSortOrder(next++);
      }
      persistence.saveAll(siblings);
    }
  }

  public static Long parentId(PageEntity page) {
    return page.getParentPage() == null ? null : page.getParentPage().getId();
  }
}
