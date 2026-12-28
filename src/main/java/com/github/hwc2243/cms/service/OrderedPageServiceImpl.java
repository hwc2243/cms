package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.persistence.PageNavigationPersistence;
import java.util.Objects;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Adds navigation placement without modifying ServiceBuilder-generated services. */
@Service
@Primary
public class OrderedPageServiceImpl extends PageServiceImpl {
  private final PageNavigationPersistence navigation;

  public OrderedPageServiceImpl(PageNavigationPersistence navigation) {
    this.navigation = navigation;
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public PageDTO create(PageDTO dto) throws ServiceException {
    validatePageAccess(dto);
    dto.setSortOrder(nextPosition(dto.getParentPageId(), null));
    return super.create(dto);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public PageDTO update(PageDTO dto) throws ServiceException {
    validatePageAccess(dto);
    var locked = navigation.lockNavigationPages(tenantDiscriminator.getOrganizationId());
    var existing = locked.stream().filter(page -> page.getId().equals(dto.getId())).findFirst()
        .orElseThrow(() -> new ServiceException("Page not found: " + dto.getId()));
    dto.setSortOrder(Objects.equals(PageOrderingService.parentId(existing), dto.getParentPageId())
        ? existing.getSortOrder() : nextPosition(dto.getParentPageId(), dto.getId()));
    return super.update(dto);
  }

  private void validatePageAccess(PageDTO dto) throws ServiceException {
    if (!hasAccess(dto)) throw new ServiceException("Access denied for page");
    if (dto.getParentPageId() != null && get(dto.getParentPageId()) == null) {
      throw new ServiceException("Parent page not found: " + dto.getParentPageId());
    }
  }

  private int nextPosition(Long parentId, Long excludedId) {
    return navigation.lockNavigationPages(tenantDiscriminator.getOrganizationId()).stream()
        .filter(page -> !Objects.equals(page.getId(), excludedId))
        .filter(page -> Objects.equals(PageOrderingService.parentId(page), parentId))
        .map(PageEntity::getSortOrder).filter(Objects::nonNull)
        .max(Integer::compareTo).orElse(-1) + 1;
  }
}
