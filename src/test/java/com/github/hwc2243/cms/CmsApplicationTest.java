package com.github.hwc2243.cms;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import com.github.hwc2243.cms.service.TenantDiscriminator;
import com.github.hwc2243.cms.service.AssetService;
import com.github.hwc2243.cms.service.CmsAssetService;
import com.github.hwc2243.cms.service.ContentComponentService;
import com.github.hwc2243.cms.dto.ContentComponentDTO;
import com.github.hwc2243.cms.model.ContentComponentBlockType;
import com.github.hwc2243.cms.model.ContentComponentStatus;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
class CmsApplicationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private TenantDiscriminator tenantDiscriminator;

  @Autowired private AssetService assets;
  @Autowired private CmsAssetService assetManagement;
  @Autowired private ContentComponentService contentComponents;

  @Test
  void standaloneApplicationUsesTheDefaultTenant() {
    org.junit.jupiter.api.Assertions.assertEquals(0L, tenantDiscriminator.getOrganizationId());
  }

  @Test
  void standaloneApplicationRendersPublishedMarkdownPage() throws Exception {
    mockMvc.perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("CMS Example")))
        .andExpect(content().string(containsString("This page is rendered from")))
        .andExpect(content().string(containsString("<strong>Markdown</strong>")))
        .andExpect(content().string(containsString("27 Basic Movements")))
        .andExpect(content().string(containsString("youtube-nocookie.com/embed/sXRoZ8epfzA")));
  }

  @Test
  void adminPageListRendersThePageEditorEntryPoint() throws Exception {
    mockMvc.perform(get("/admin/pages"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Pages")))
        .andExpect(content().string(containsString("CMS Example")))
        .andExpect(content().string(containsString("New page")))
        .andExpect(content().string(containsString("id=\"cms-pages-table\"")));
  }

  @Test
  void componentListRendersWithDefaultHostHooks() throws Exception {
    mockMvc.perform(get("/admin/components"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Inline page components")))
        .andExpect(content().string(containsString("id=\"cms-inline-components-table\"")));
  }

  @Test
  void adminAssetLibraryListsSeededYoutubeAsset() throws Exception {
    mockMvc.perform(get("/admin/assets"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Assets")))
        .andExpect(content().string(containsString("27 Basic Movements")))
        .andExpect(content().string(containsString("Add asset")))
        .andExpect(content().string(containsString("id=\"cms-assets-table\"")));
  }

  @Test
  void assetCreationFormsRenderSeparately() throws Exception {
    mockMvc.perform(get("/admin/assets/youtube/new"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("YouTube URL")));
    mockMvc.perform(get("/admin/assets/document/new"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Document Library file")));
    mockMvc.perform(get("/admin/assets/999999"))
        .andExpect(status().isNotFound());
  }

  @Test
  @Transactional
  void assetCanBeCreatedEditedAndDeletedWithoutChangingItsIdentity() throws Exception {
    mockMvc.perform(post("/admin/assets/youtube").param("name", "New test asset")
        .param("description", "Test").param("url", "https://youtu.be/sXRoZ8epfzA"))
        .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/assets"));
    var asset = assets.findAll().stream().filter(a -> "New test asset".equals(a.getName())).findFirst().orElseThrow();
    mockMvc.perform(get("/admin/assets/" + asset.getId()))
        .andExpect(status().isOk()).andExpect(content().string(containsString("New test asset")));
    mockMvc.perform(post("/admin/assets/" + asset.getId()).param("name", "Updated asset")
        .param("description", "Updated").param("url", "https://www.youtube.com/watch?v=sXRoZ8epfzA"))
        .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/assets"));
    var updated = assets.get(asset.getId());
    org.junit.jupiter.api.Assertions.assertEquals("Updated asset", updated.getName());
    org.junit.jupiter.api.Assertions.assertEquals(asset.getCreatedAt(), updated.getCreatedAt());
    org.junit.jupiter.api.Assertions.assertEquals(asset.getStatus(), updated.getStatus());
    mockMvc.perform(post("/admin/assets/" + asset.getId() + "/delete"))
        .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/assets"));
    org.junit.jupiter.api.Assertions.assertNull(assets.get(asset.getId()));
  }

  @Test
  void invalidAssetFormPreservesSubmittedValues() throws Exception {
    mockMvc.perform(post("/admin/assets/youtube").param("name", "Keep my name")
        .param("description", "Keep my description").param("url", "https://example.com/invalid"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Only YouTube URLs are supported")))
        .andExpect(content().string(containsString("Keep my name")))
        .andExpect(content().string(containsString("Keep my description")));
  }

  @Test
  @Transactional
  void referencedAssetCannotBeDeleted() throws Exception {
    var asset = assetManagement.createYoutubeAsset("Referenced test", "", "https://youtu.be/sXRoZ8epfzA", "test");
    ContentComponentDTO block = new ContentComponentDTO();
    block.setOrganizationId(tenantDiscriminator.getOrganizationId());
    block.setComponentKey("asset.delete.test");
    block.setBlockType(ContentComponentBlockType.VIDEO);
    block.setStatus(ContentComponentStatus.DRAFT);
    block.setPrimaryAssetId(asset.getId());
    contentComponents.create(block);
    mockMvc.perform(post("/admin/assets/" + asset.getId() + "/delete"))
        .andExpect(status().is3xxRedirection());
    org.junit.jupiter.api.Assertions.assertNotNull(assets.get(asset.getId()));
  }
}
