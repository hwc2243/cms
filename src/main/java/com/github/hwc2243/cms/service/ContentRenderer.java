package com.github.hwc2243.cms.service;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts authored content into HTML that is safe to render with Thymeleaf
 * using {@code th:utext}.
 */
@Service("contentRenderer")
public class ContentRenderer {

  private static final Pattern SAFE_COLOR = Pattern.compile(
      "(?i)(?:^|;)\\s*color\\s*:\\s*(#[0-9a-f]{3,8}|rgb\\(\\s*\\d{1,3}\\s*,\\s*\\d{1,3}\\s*,\\s*\\d{1,3}\\s*\\)|rgba\\(\\s*\\d{1,3}\\s*,\\s*\\d{1,3}\\s*,\\s*\\d{1,3}\\s*,\\s*(?:0|1|0?\\.\\d+)\\s*\\))\\s*(?:;|$)");

  private final Parser markdownParser;
  private final HtmlRenderer markdownRenderer;
  private final Safelist safelist;

  public ContentRenderer() {
    this.markdownParser = Parser.builder().build();
    this.markdownRenderer = HtmlRenderer.builder()
        .escapeHtml(true)
        .sanitizeUrls(true)
        .build();
    this.safelist = Safelist.relaxed()
        .preserveRelativeLinks(true)
        .addProtocols("a", "href", "http", "https", "mailto")
        .addProtocols("img", "src", "http", "https")
        // Style is retained only long enough for sanitize() to extract a safe
        // color declaration. No arbitrary style is emitted.
        .addAttributes(":all", "style");
  }

  public String markdown(String source) {
    if (source == null || source.isBlank()) {
      return "";
    }
    Node document = markdownParser.parse(source);
    return sanitize(markdownRenderer.render(document));
  }

  public String richText(String source) {
    return sanitize(source);
  }

  public String sanitize(String html) {
    if (html == null || html.isBlank()) {
      return "";
    }
    String cleaned = Jsoup.clean(html, "", safelist, new Document.OutputSettings()
        .prettyPrint(false));
    Document document = Jsoup.parseBodyFragment(cleaned);
    for (Element element : document.body().getAllElements()) {
      String style = element.attr("style");
      element.removeAttr("style");
      if (!"span".equals(element.normalName())) {
        continue;
      }
      Matcher color = SAFE_COLOR.matcher(style);
      if (color.find()) {
        element.attr("style", "color: " + color.group(1));
      }
    }
    return document.body().html();
  }
}
