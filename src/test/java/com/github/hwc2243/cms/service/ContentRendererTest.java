package com.github.hwc2243.cms.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ContentRendererTest {

  private final ContentRenderer renderer = new ContentRenderer();

  @Test
  void rendersMarkdownAsSafeHtml() {
    String html = renderer.markdown("# Title\n\nThis is **important**.");

    assertTrue(html.contains("<h1>Title</h1>"));
    assertTrue(html.contains("<strong>important</strong>"));
  }

  @Test
  void stripsUnsafeMarkdownHtmlAndEventHandlers() {
    String html = renderer.markdown("<script>alert('x')</script>\n\n[link](javascript:alert(1))");

    assertFalse(html.contains("<script"));
    assertFalse(html.contains("onclick="));
    assertFalse(html.contains("javascript:"));
  }

  @Test
  void preservesAuthoredLinksAndRemovesUnsafeUrls() {
    String html = renderer.richText("<p><a href=\"https://example.com\">Website</a> "
        + "<a href=\"/content/about\">About</a> "
        + "<a href=\"mailto:info@example.com\">Email</a> "
        + "<a href=\"javascript:alert(1)\">Unsafe</a></p>");
    assertTrue(html.contains("href=\"https://example.com\""));
    assertTrue(html.contains("href=\"/content/about\""));
    assertTrue(html.contains("href=\"mailto:info@example.com\""));
    assertFalse(html.contains("javascript:"));
  }

  @Test
  void preservesMultipleImageLayoutsAndClearBreakAcrossSanitization() {
    String html = renderer.richText("<img src=\"/cms/asset/files/1/download\" alt=\"First\" data-cms-asset-id=\"5\" class=\"cms-image cms-image-left cms-image-width-small evil\" onerror=\"alert(1)\">"
        + "<p>Text beside the first image</p>"
        + "<img src=\"/cms/asset/files/2/download\" alt=\"Second\" data-cms-asset-id=\"6\" class=\"cms-image cms-image-right cms-image-width-medium\">"
        + "<p class=\"cms-image-clear evil\"><br></p><p>Below both images</p>");
    assertTrue(html.contains("cms-image-left cms-image-width-small"));
    assertTrue(html.contains("cms-image-right cms-image-width-medium"));
    assertTrue(html.contains("data-cms-asset-id=\"5\""));
    assertTrue(html.contains("data-cms-asset-id=\"6\""));
    assertTrue(html.contains("class=\"cms-image-clear\""));
    assertFalse(html.contains("evil"));
    assertFalse(html.contains("onerror"));
    org.junit.jupiter.api.Assertions.assertEquals(html, renderer.richText(html));
  }

  @Test
  void rejectsUnsafeImageSourceAndArbitraryLayoutStyles() {
    String html = renderer.richText("<img src=\"javascript:alert(1)\" data-cms-asset-id=\"bad\" class=\"position-fixed\" style=\"position:fixed;float:left\">");
    assertFalse(html.contains("javascript:"));
    assertFalse(html.contains("position"));
    assertFalse(html.contains("float:"));
    assertFalse(html.contains("data-cms-asset-id"));
  }

  @Test
  void sanitizesRichTextHtml() {
    String html = renderer.richText(
        "<p><span style=\"color: #ff0000; position: fixed\">Hello</span></p>"
            + "<img src=\"/image.png\" onerror=\"bad()\"><iframe src=\"evil\"></iframe>");

    assertTrue(html.contains("<p><span style=\"color: #ff0000\">Hello</span></p>"));
    assertTrue(html.contains("style=\"color: #ff0000\""));
    assertFalse(html.contains("position"));
    assertTrue(html.contains("<img"));
    assertFalse(html.contains("onerror"));
    assertFalse(html.contains("iframe"));
  }
}
