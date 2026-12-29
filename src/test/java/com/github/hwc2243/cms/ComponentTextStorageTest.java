package com.github.hwc2243.cms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.hwc2243.cms.dto.ContentComponentDTO;
import com.github.hwc2243.cms.model.ContentComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentContentState;
import com.github.hwc2243.cms.service.ContentComponentManagementService;
import com.github.hwc2243.cms.service.ContentComponentService;
import com.github.hwc2243.cms.service.ContentDraftRequest;
import com.github.hwc2243.cms.service.ContentManagementService;
import com.github.hwc2243.cms.service.PageComponentInput;
import com.github.hwc2243.cms.service.PageComponentService;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ComponentTextStorageTest {
  private static final String BODY = "<p>Long rich text: café 日本語.</p>".repeat(200);
  private static final String METADATA = "{\"description\":\"" + "Long metadata ".repeat(100) + "\"}";

  @Autowired ContentManagementService pages;
  @Autowired PageComponentService blocks;
  @Autowired ContentComponentManagementService components;
  @Autowired ContentComponentService componentStorage;
  @Autowired EntityManager entityManager;

  @Test
  void longRichTextAndMetadataSurvivePagePublication() throws Exception {
    var page = pages.createDraft(new ContentDraftRequest("long-text-page", "Long page", "Summary",
        List.of(new PageComponentInput(0, PageComponentBlockType.RICH_TEXT,
            "Heading", BODY, null, List.of(), METADATA, true))), "test");
    entityManager.flush();
    entityManager.clear();
    assertEquals(BODY, pages.previewPage(page.getId()).components().getFirst().source());
    pages.publishPage(page.getId(), "test");
    entityManager.flush();
    entityManager.clear();
    var published = blocks.findAll().stream().filter(block -> page.getId().equals(block.getPageId()))
        .filter(block -> block.getContentState() == PageComponentContentState.PUBLISHED).findFirst().orElseThrow();
    assertEquals(BODY, published.getBody());
    assertEquals(METADATA, published.getMetadataJson());
  }

  @Test
  void standaloneComponentsPersistLongBodiesMetadataAndAssetLists() throws Exception {
    ContentComponentDTO draft = new ContentComponentDTO();
    draft.setComponentKey("long.text.storage");
    draft.setTitle("Long standalone content");
    draft.setBlockType(ContentComponentBlockType.RICH_TEXT);
    draft.setBody(BODY);
    draft.setMetadataJson(METADATA);
    // Exercise the storage of long lists without requiring hundreds of document assets.
    String ids = "123456789,".repeat(100) + "987654321";
    draft.setSecondaryAssetIds(ids);
    var saved = components.createDraft(draft, "test");
    components.publish(saved.getId(), "test");
    entityManager.flush();
    entityManager.clear();
    var loaded = componentStorage.get(saved.getId());
    assertEquals(BODY, loaded.getBody());
    assertEquals(METADATA, loaded.getMetadataJson());
    assertEquals(ids, loaded.getSecondaryAssetIds());
    assertTrue(components.getPublished(saved.getId()).html().contains("café 日本語"));
  }
}
