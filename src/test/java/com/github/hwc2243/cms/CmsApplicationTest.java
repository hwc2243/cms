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
  void pageEditorRendersSharedBodiesAndNewBlockTemplate() throws Exception {
    mockMvc.perform(get("/admin/pages/new"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("page-component-template")))
        .andExpect(content().string(containsString("page-editor.js")))
        .andExpect(content().string(containsString("data-convert-url=\"/admin/pages/convert\"")));
  }

  @Test
  @Transactional
  void wholePageSavesMixedComponentBodiesInSubmittedOrder() throws Exception {
    mockMvc.perform(post("/admin/pages").param("slug", "mixed-editor-test").param("title", "Mixed editors")
        .param("componentType", "RICH_TEXT", "MARKDOWN").param("heading", "Rich", "Markdown")
        .param("body", "<p><strong>Rich body, first</strong></p>", "**Markdown body, second**"))
        .andExpect(status().is3xxRedirection());
    var page = testPageService.fetchByParentPageIdAndSlug(null, "mixed-editor-test");
    var original = contentManagementForTest.previewPage(page.getId());
    org.junit.jupiter.api.Assertions.assertEquals("<p><strong>Rich body, first</strong></p>", original.components().get(0).source());
    org.junit.jupiter.api.Assertions.assertEquals("**Markdown body, second**", original.components().get(1).source());
    mockMvc.perform(get("/admin/pages/" + page.getId()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("data-cms-editor")))
        .andExpect(content().string(containsString("Rich body")))
        .andExpect(content().string(containsString("Markdown body")));
    mockMvc.perform(post("/admin/pages/" + page.getId() + "/draft")
        .param("slug", page.getSlug()).param("title", page.getTitle())
        .param("componentType", "MARKDOWN", "RICH_TEXT").param("heading", "Markdown", "Rich")
        .param("body", "**Markdown body**", "<p><strong>Rich body</strong></p>"))
        .andExpect(status().is3xxRedirection());
    var preview = contentManagementForTest.previewPage(page.getId());
    org.junit.jupiter.api.Assertions.assertEquals("Markdown", preview.components().get(0).heading());
    org.junit.jupiter.api.Assertions.assertEquals("Rich", preview.components().get(1).heading());
  }

  @Autowired private com.github.hwc2243.cms.service.PageService testPageService;
  @Autowired private com.github.hwc2243.cms.service.ContentManagementService contentManagementForTest;

  @Test
  @Transactional
  void pageMetadataAndContentPublishTogether() throws Exception {
    mockMvc.perform(post("/admin/pages").param("slug", "seo-test").param("title", "Original title")
        .param("summary", "Original summary").param("seoTitle", "Original SEO")
        .param("metaDescription", "Original description").param("componentType", "RICH_TEXT")
        .param("heading", "").param("body", "<p>Original content</p>").param("primaryAssetId", ""))
        .andExpect(status().is3xxRedirection());
    var page = testPageService.fetchByParentPageIdAndSlug(null, "seo-test");
    mockMvc.perform(post("/admin/pages/" + page.getId() + "/publish")).andExpect(status().is3xxRedirection());
    mockMvc.perform(post("/admin/pages/" + page.getId() + "/draft")
        .param("slug", "seo-test").param("title", "New title").param("summary", "New summary")
        .param("seoTitle", "New <SEO> & title").param("metaDescription", "Description \"quoted\" & safe")
        .param("componentType", "RICH_TEXT").param("heading", "")
        .param("body", "<p>New content</p>").param("primaryAssetId", ""))
        .andExpect(status().is3xxRedirection());
    mockMvc.perform(get("/content/seo-test"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("<title>Original SEO</title>")))
        .andExpect(content().string(containsString("Original summary")))
        .andExpect(content().string(containsString("Original content")));
    mockMvc.perform(get("/admin/pages/" + page.getId() + "/preview"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("New &lt;SEO&gt; &amp; title")))
        .andExpect(content().string(containsString("New content")));
    mockMvc.perform(get("/admin/pages/" + page.getId()))
        .andExpect(content().string(containsString("New &lt;SEO&gt; &amp; title")));
    mockMvc.perform(post("/admin/pages/" + page.getId() + "/publish")).andExpect(status().is3xxRedirection());
    mockMvc.perform(get("/content/seo-test"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("<title>New &lt;SEO&gt; &amp; title</title>")))
        .andExpect(content().string(containsString("Description &quot;quoted&quot; &amp; safe")))
        .andExpect(content().string(containsString("New summary")))
        .andExpect(content().string(containsString("New content")));
    mockMvc.perform(post("/admin/pages/" + page.getId() + "/draft")
        .param("slug", "seo-test").param("title", "Fallback title").param("seoTitle", "")
        .param("metaDescription", "").param("componentType", "RICH_TEXT")
        .param("heading", "").param("body", "<p>New content</p>").param("primaryAssetId", ""));
    mockMvc.perform(post("/admin/pages/" + page.getId() + "/publish"));
    mockMvc.perform(get("/content/seo-test")).andExpect(status().isOk())
        .andExpect(content().string(containsString("<title>Fallback title</title>")))
        .andExpect(content().string(org.hamcrest.Matchers.not(containsString("name=\"description\""))));
  }

  @Test
  @Transactional
  void publishButtonSavesSubmittedPageAndMetadata() throws Exception {
    mockMvc.perform(post("/admin/pages/create-and-publish").param("slug", "one-button")
        .param("title", "First title").param("seoTitle", "First SEO").param("metaDescription", "First description")
        .param("componentType", "RICH_TEXT").param("heading", "").param("body", "<p>First body</p>")
        .param("primaryAssetId", ""))
        .andExpect(status().is3xxRedirection());
    var page = testPageService.fetchByParentPageIdAndSlug(null, "one-button");
    org.junit.jupiter.api.Assertions.assertEquals(com.github.hwc2243.cms.model.PageStatus.PUBLISHED, page.getStatus());
    mockMvc.perform(post("/admin/pages/" + page.getId() + "/save-and-publish")
        .param("slug", "one-button").param("title", "New title").param("seoTitle", "New SEO")
        .param("metaDescription", "New description").param("componentType", "RICH_TEXT")
        .param("heading", "").param("body", "<p>New body</p>").param("primaryAssetId", ""))
        .andExpect(status().is3xxRedirection());
    mockMvc.perform(get("/content/one-button")).andExpect(status().isOk())
        .andExpect(content().string(containsString("<title>New SEO</title>")))
        .andExpect(content().string(containsString("New description")))
        .andExpect(content().string(containsString("New body")));
  }

  @Test
  void failedCreateAndPublishDoesNotLeaveAPartialDraft() throws Exception {
    mockMvc.perform(post("/admin/pages/create-and-publish").param("slug", "failed-publish-rollback")
        .param("title", "No components").param("seoTitle", "SEO").param("metaDescription", "Description"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/admin/pages/new"));
    org.junit.jupiter.api.Assertions.assertNull(
        testPageService.fetchByParentPageIdAndSlug(null, "failed-publish-rollback"));
  }

  @Test
  @Transactional
  void singlePageComponentRetainsCommasOnCreateAndUpdate() throws Exception {
    String body = "<p>Whether you're stepping onto the mat or looking to level up your training, our Winter 2027 session starts in January.</p>";
    String heading = "Karate, ages 5+";
    mockMvc.perform(post("/admin/pages").param("slug", "commas-test").param("title", "Commas")
        .param("componentType", "RICH_TEXT").param("heading", heading).param("body", body)
        .param("primaryAssetId", ""))
        .andExpect(status().is3xxRedirection());
    var page = testPageService.fetchByParentPageIdAndSlug(null, "commas-test");
    var component = contentManagementForTest.previewPage(page.getId()).components().getFirst();
    org.junit.jupiter.api.Assertions.assertEquals(body, component.source());
    org.junit.jupiter.api.Assertions.assertEquals(heading, component.heading());
    String updated = body + "<p>Tuesday, January 5, 2027</p>";
    mockMvc.perform(post("/admin/pages/" + page.getId() + "/draft")
        .param("slug", page.getSlug()).param("title", page.getTitle())
        .param("componentType", "RICH_TEXT").param("heading", heading).param("body", updated)
        .param("primaryAssetId", ""))
        .andExpect(status().is3xxRedirection());
    component = contentManagementForTest.previewPage(page.getId()).components().getFirst();
    org.junit.jupiter.api.Assertions.assertEquals(updated, component.source());
    org.junit.jupiter.api.Assertions.assertEquals(heading, component.heading());
  }

  @Test
  void pageFormatConversionUsesPageEndpoint() throws Exception {
    mockMvc.perform(post("/admin/pages/convert").contentType("application/json")
        .content("{\"source\":\"**Hello**\",\"fromType\":\"MARKDOWN\",\"toType\":\"RICH_TEXT\"}"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("<strong>Hello</strong>")));
    mockMvc.perform(post("/admin/pages/convert").contentType("application/json")
        .content("{\"source\":\"Hello\",\"fromType\":\"RICH_TEXT\",\"toType\":\"MARKDOWN\",\"pageId\":999999}"))
        .andExpect(status().isNotFound());
  }

  @Test
  void componentFormatConversionEndpointReturnsHtmlAndValidatesTypes() throws Exception {
    mockMvc.perform(post("/admin/components/convert").contentType("application/json")
        .content("{\"source\":\"**Hello**\",\"fromType\":\"MARKDOWN\",\"toType\":\"RICH_TEXT\"}"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("<strong>Hello</strong>")));
    mockMvc.perform(post("/admin/components/convert").contentType("application/json")
        .content("{\"source\":\"Hello\",\"fromType\":\"UNKNOWN\",\"toType\":\"RICH_TEXT\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  @Transactional
  void navbarIncludesPublishedDescendantsAndKeepsParentLink() throws Exception {
    var root = testPageService.fetchByParentPageIdAndSlug(null, "welcome");
    var child = navigationPage("history", "History menu test", root.getId(), true);
    navigationPage("early-years", "Early years menu test", child.getId(), true);
    var draft = navigationPage("draft-menu", "Draft menu test", root.getId(), false);
    navigationPage("hidden-child", "Unreachable menu test", draft.getId(), true);
    var response = mockMvc.perform(get("/content/welcome/history"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("href=\"/content/welcome\"")))
        .andExpect(content().string(containsString("href=\"/content/welcome/history\"")))
        .andExpect(content().string(containsString("href=\"/content/welcome/history/early-years\"")))
        .andExpect(content().string(containsString("cms-page-dropdown")))
        .andReturn().getResponse().getContentAsString();
    org.junit.jupiter.api.Assertions.assertFalse(response.contains("Draft menu test"));
    org.junit.jupiter.api.Assertions.assertFalse(response.contains("Unreachable menu test"));
    var html = org.jsoup.Jsoup.parse(response);
    org.junit.jupiter.api.Assertions.assertEquals("page",
        html.selectFirst("a[href='/content/welcome/history']").attr("aria-current"));
    org.junit.jupiter.api.Assertions.assertTrue(
        html.selectFirst("a[href='/content/welcome']").hasClass("active"));
  }

  private com.github.hwc2243.cms.dto.PageDTO navigationPage(String slug, String title, Long parent, boolean published)
      throws Exception {
    var page = new com.github.hwc2243.cms.dto.PageDTO();
    page.setSlug(slug);
    page.setTitle(title);
    page.setParentPageId(parent);
    page.setOrganizationId(tenantDiscriminator.getOrganizationId());
    page.setStatus(published ? com.github.hwc2243.cms.model.PageStatus.PUBLISHED : com.github.hwc2243.cms.model.PageStatus.DRAFT);
    return testPageService.create(page);
  }

  @Test
  void publicPageRendersRootNavigationHook() throws Exception {
    mockMvc.perform(get("/content/welcome"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("class=\"cms-root-navigation\"")))
        .andExpect(content().string(containsString("data-dropdown-trigger=\"hover\"")))
        .andExpect(content().string(containsString("<span>Content</span>")))
        .andExpect(content().string(containsString("aria-current=\"page\"")))
        .andExpect(content().string(containsString("href=\"/content/welcome\"")));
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

  @Test
  @Transactional
  void richTextComponentEditorIncludesImagePickerAndLayoutControls() throws Exception {
    ContentComponentDTO block = new ContentComponentDTO();
    block.setOrganizationId(tenantDiscriminator.getOrganizationId());
    block.setComponentKey("image.editor.test");
    block.setBlockType(ContentComponentBlockType.RICH_TEXT);
    block.setStatus(ContentComponentStatus.DRAFT);
    block.setBody("<p>Details</p>");
    var saved = contentComponents.create(block);
    mockMvc.perform(get("/admin/components/" + saved.getId()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("id=\"image-popup\"")))
        .andExpect(content().string(containsString("Start below images")))
        .andExpect(content().string(containsString("cms-content-media.css")));
  }

  @Test
  @Transactional
  void embeddedAssetReferenceAlsoPreventsDeletion() throws Exception {
    var asset = assetManagement.createYoutubeAsset("Embedded reference test", "", "https://youtu.be/sXRoZ8epfzA", "test");
    ContentComponentDTO block = new ContentComponentDTO();
    block.setOrganizationId(tenantDiscriminator.getOrganizationId());
    block.setComponentKey("asset.embedded.test");
    block.setBlockType(ContentComponentBlockType.RICH_TEXT);
    block.setStatus(ContentComponentStatus.DRAFT);
    block.setBody("<img src=\"/image\" data-cms-asset-id=\"" + asset.getId() + "\">");
    contentComponents.create(block);
    org.junit.jupiter.api.Assertions.assertThrows(com.github.hwc2243.cms.service.ServiceException.class,
        () -> assetManagement.deleteAsset(asset.getId()));
    org.junit.jupiter.api.Assertions.assertNotNull(assets.get(asset.getId()));
  }
}
