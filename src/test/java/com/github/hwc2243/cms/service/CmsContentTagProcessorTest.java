package com.github.hwc2243.cms.service;

import static org.junit.jupiter.api.Assertions.*;

import com.github.hwc2243.cms.controller.CmsAdminAccessDeniedException;
import com.github.hwc2243.cms.controller.CmsAdminAction;
import com.github.hwc2243.cms.controller.CmsAdminAuthorization;
import com.github.hwc2243.cms.model.ContentComponentBlockType;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.context.IExpressionContext;
import org.thymeleaf.dialect.AbstractProcessorDialect;
import org.thymeleaf.linkbuilder.ILinkBuilder;
import org.thymeleaf.processor.IProcessor;

class CmsContentTagProcessorTest {

  private final RenderedContentComponent component = new RenderedContentComponent(
      42L, "home.intro", "Home", ContentComponentBlockType.RICH_TEXT,
      "Welcome", "<p>Published content</p>", null, null);

  @Test
  void authorizedEditorGetsConfiguredContextRelativeEditLink() {
    String html = render(component, (action, id) -> {
      assertEquals(CmsAdminAction.MANAGE_CONTENT_COMPONENTS, action);
      assertEquals(42L, id);
    });
    assertTrue(html.contains("cms-content-editable"));
    assertTrue(html.contains("tabindex=\"0\""));
    assertTrue(html.contains("href=\"/usma/cms/admin/components/42\""));
    assertTrue(html.contains("/usma/css/cms-content-edit.css"));
    assertTrue(html.contains("<p>Published content</p>"));
  }

  @Test
  void deniedUserStillSeesContentWithoutEditorControls() {
    String html = render(component, (action, id) -> {
      throw new CmsAdminAccessDeniedException(action, id);
    });
    assertTrue(html.contains("<p>Published content</p>"));
    assertFalse(html.contains("cms-content-editable"));
    assertFalse(html.contains("/cms/admin/components"));
    assertFalse(html.contains("tabindex"));
  }

  @Test
  void missingContentDoesNotInvokeAuthorizationOrRenderControls() {
    assertEquals("", render(null, (action, id) -> fail("No content to authorize")));
  }

  private String render(RenderedContentComponent published, CmsAdminAuthorization authorization) {
    ContentComponentManagementService service = new ContentComponentManagementService(
        null, null, null, null) {
      @Override
      public RenderedContentComponent getPublished(String key) {
        assertEquals("home.intro", key);
        return published;
      }
    };
    CmsContentTagProcessor processor = new CmsContentTagProcessor(
        service, authorization, "/cms/admin/components/");
    SpringTemplateEngine engine = new SpringTemplateEngine();
    engine.addDialect(new AbstractProcessorDialect("CMS", "cms", 1000) {
      @Override
      public Set<IProcessor> getProcessors(String prefix) { return Set.of(processor); }
    });
    engine.setLinkBuilder(new ILinkBuilder() {
      public String getName() { return "test-context-path"; }
      public Integer getOrder() { return 1; }
      public String buildLink(IExpressionContext context, String base, Map<String, Object> params) {
        return "/usma" + base;
      }
    });
    return engine.process("<cms:content key=\"home.intro\"></cms:content>", new Context());
  }
}
