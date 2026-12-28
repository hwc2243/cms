package com.github.hwc2243.cms.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ContentFormatConverterTest {
  private final ContentRenderer renderer = new ContentRenderer();
  private final ContentFormatConverter converter = new ContentFormatConverter(renderer);

  @Test
  void markdownBecomesSanitizedRichText() {
    String html = converter.convert("# Title\n\n**Bold** and [About](/content/about)", "MARKDOWN", "RICH_TEXT");
    assertTrue(html.contains("<h1>Title</h1>"));
    assertTrue(html.contains("<strong>Bold</strong>"));
    assertTrue(html.contains("href=\"/content/about\""));
  }

  @Test
  void richTextReturnsToMarkdownWithLinksImagesAndLists() {
    String source = "<h2>Title</h2><p><strong>Bold</strong> and <em>italic</em> "
        + "<a href=\"/about\">About</a></p><ul><li>One<ul><li>Nested</li></ul></li><li>Two</li></ul>"
        + "<img src=\"/cms/asset/files/1/download\" alt=\"Photo\" class=\"cms-image cms-image-left\">";
    String markdown = converter.convert(source, "RICH_TEXT", "MARKDOWN");
    assertTrue(markdown.contains("## Title"));
    assertTrue(markdown.contains("**Bold**"));
    String html = renderer.markdown(markdown);
    assertTrue(html.contains("<strong>Bold</strong>"));
    assertTrue(html.contains("<em>italic</em>"));
    assertTrue(html.contains("href=\"/about\""));
    assertTrue(html.contains("src=\"/cms/asset/files/1/download\""));
    assertTrue(html.contains("<ul>"));
    assertFalse(html.contains("cms-image-left"));
  }

  @Test
  void codeAndLiteralMarkdownCharactersSurviveRoundTrip() {
    String markdown = converter.convert("<p>Literal *stars* and [brackets]</p><pre><code>a &lt; b\n```</code></pre>", "RICH_TEXT", "MARKDOWN");
    String html = renderer.markdown(markdown);
    assertTrue(html.contains("Literal *stars* and [brackets]"));
    assertTrue(html.contains("a &lt; b"));
    assertTrue(html.contains("<pre><code>"));
  }

  @Test
  void conversionRemovesScriptsAndPreservesEmptyContent() {
    String markdown = converter.convert("<p>Hello</p><script>alert(1)</script><a href=\"javascript:bad()\">Link</a>", "RICH_TEXT", "MARKDOWN");
    assertFalse(markdown.contains("alert"));
    assertFalse(markdown.contains("javascript:"));
    assertEquals("", converter.convert(null, "RICH_TEXT", "MARKDOWN"));
  }
}
