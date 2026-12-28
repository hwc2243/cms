package com.github.hwc2243.cms;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.model.PageStatus;
import com.github.hwc2243.cms.persistence.PagePersistence;
import com.github.hwc2243.cms.service.CmsNavigationService;
import com.github.hwc2243.cms.service.PageOrderingService;
import com.github.hwc2243.cms.service.PageService;
import com.github.hwc2243.cms.service.ServiceException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PageOrderingTest {
  @Autowired PageService pages;
  @Autowired PageOrderingService ordering;
  @Autowired PagePersistence persistence;
  @Autowired CmsNavigationService navigation;
  @Autowired MockMvc mvc;

  private PageDTO page(String slug, Long parentId, PageStatus status) throws Exception {
    PageDTO page = new PageDTO();
    page.setOrganizationId(0L);
    page.setSlug(slug);
    page.setTitle(slug);
    page.setParentPageId(parentId);
    page.setStatus(status);
    page.setVersion(1);
    return pages.create(page);
  }

  private List<Long> children(Long parentId) throws Exception {
    return ordering.groups().stream().filter(group -> parentId.equals(group.parentId()))
        .findFirst().orElseThrow().pages().stream().map(PageDTO::getId).toList();
  }

  @Test
  void movesAreSiblingScopedAndPublishedTreeUsesTheSavedOrder() throws Exception {
    var parent = page("order-parent", null, PageStatus.PUBLISHED);
    var first = page("z-first", parent.getId(), PageStatus.PUBLISHED);
    var draft = page("order-draft", parent.getId(), PageStatus.DRAFT);
    var last = page("a-last", parent.getId(), PageStatus.PUBLISHED);
    var unrelated = page("order-unrelated", null, PageStatus.PUBLISHED);
    ordering.move(last.getId(), "up", "editor");
    ordering.move(last.getId(), "up", "editor");
    assertEquals(List.of(last.getId(), first.getId(), draft.getId()), children(parent.getId()));
    var branch = navigation.publishedTree().stream().filter(item -> item.id().equals(parent.getId()))
        .findFirst().orElseThrow();
    assertEquals(List.of(last.getId(), first.getId()), branch.children().stream().map(item -> item.id()).toList());
    assertEquals("order-parent/a-last", branch.children().getFirst().path());
    assertEquals(unrelated.getSortOrder(), pages.get(unrelated.getId()).getSortOrder());
    var saved = pages.get(last.getId());
    assertEquals(PageStatus.PUBLISHED, saved.getStatus());
    assertEquals(1, saved.getVersion());
    assertEquals("editor", saved.getUpdatedBy());
    assertEquals(last.getSlug(), saved.getSlug());
    ordering.move(last.getId(), "down", "editor");
    assertEquals(List.of(first.getId(), last.getId(), draft.getId()), children(parent.getId()));
  }

  @Test
  void newPagesAndReparentedPagesAppendAndEditsPreserveOrder() throws Exception {
    var parent = page("append-parent", null, PageStatus.PUBLISHED);
    var otherParent = page("append-other", null, PageStatus.PUBLISHED);
    var first = page("append-first", parent.getId(), PageStatus.DRAFT);
    var second = page("append-second", parent.getId(), PageStatus.DRAFT);
    assertEquals(0, first.getSortOrder());
    assertEquals(1, second.getSortOrder());
    ordering.move(second.getId(), "up", "editor");
    second.setTitle("Changed title");
    second.setSortOrder(99); // A stale edit must not overwrite a navigation change.
    var saved = pages.update(second);
    assertEquals(0, saved.getSortOrder());
    var destination = page("append-destination", otherParent.getId(), PageStatus.DRAFT);
    saved.setParentPageId(otherParent.getId());
    saved = pages.update(saved);
    assertEquals(destination.getSortOrder() + 1, saved.getSortOrder());
    assertEquals(List.of(destination.getId(), saved.getId()), children(otherParent.getId()));
    assertEquals(List.of(first.getId()), children(parent.getId()));
  }

  @Test
  void backfillUsesIdOrderPerSiblingGroupAndIsSafeToRerun() throws Exception {
    var parent = page("legacy-parent", null, PageStatus.PUBLISHED);
    var first = page("legacy-z", parent.getId(), PageStatus.DRAFT);
    var second = page("legacy-a", parent.getId(), PageStatus.PUBLISHED);
    persistence.findById(first.getId()).orElseThrow().setSortOrder(null);
    persistence.findById(second.getId()).orElseThrow().setSortOrder(null);
    persistence.flush();
    ordering.backfillCurrentTenant();
    assertEquals(0, pages.get(first.getId()).getSortOrder());
    assertEquals(1, pages.get(second.getId()).getSortOrder());
    ordering.move(second.getId(), "up", "editor");
    ordering.backfillCurrentTenant();
    assertEquals(List.of(second.getId(), first.getId()), children(parent.getId()));
  }

  @Test
  void boundariesAreNoOpsAndInvalidDirectionsAreRejected() throws Exception {
    var parent = page("boundary-parent", null, PageStatus.DRAFT);
    var only = page("boundary-only", parent.getId(), PageStatus.DRAFT);
    ordering.move(only.getId(), "up", "editor");
    ordering.move(only.getId(), "down", "editor");
    assertEquals(0, pages.get(only.getId()).getSortOrder());
    assertThrows(ServiceException.class, () -> ordering.move(only.getId(), "sideways", "editor"));
    assertThrows(ServiceException.class, () -> ordering.move(only.getId(), null, "editor"));
  }

  @Test
  void anotherTenantsPagesCannotBeListedMovedOrBackfilled() throws Exception {
    PageEntity foreign = new PageEntity();
    foreign.setOrganizationId(987L);
    foreign.setSlug("foreign-order-page");
    foreign.setTitle("Foreign page");
    foreign.setStatus(PageStatus.DRAFT);
    persistence.saveAndFlush(foreign);
    assertTrue(ordering.groups().stream().flatMap(group -> group.pages().stream())
        .noneMatch(page -> page.getId().equals(foreign.getId())));
    ordering.backfillCurrentTenant();
    assertNull(persistence.findById(foreign.getId()).orElseThrow().getSortOrder());
    assertThrows(ServiceException.class, () -> ordering.move(foreign.getId(), "up", "editor"));
  }

  @Test
  void adminScreenRendersAndMoveEndpointPersistsOrder() throws Exception {
    var parent = page("screen-parent", null, PageStatus.PUBLISHED);
    var first = page("screen-first", parent.getId(), PageStatus.PUBLISHED);
    var second = page("screen-second", parent.getId(), PageStatus.PUBLISHED);
    mvc.perform(get("/admin/pages/order")).andExpect(status().isOk())
        .andExpect(content().string(org.hamcrest.Matchers.containsString("Move screen-second up")))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("/admin/pages/" + second.getId() + "/move")));
    mvc.perform(post("/admin/pages/" + second.getId() + "/move").param("direction", "up"))
        .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/pages/order"));
    assertEquals(List.of(second.getId(), first.getId()), children(parent.getId()));
  }
}
