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
  private static final Pattern SAFE_TEXT_ALIGN = Pattern.compile(
      "(?i)(?:^|;)\\s*text-align\\s*:\\s*(left|center|right|justify)\\s*(?:;|$)");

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
        .addAttributes("img", "class", "data-cms-asset-id")
        .addAttributes("td", "colspan", "rowspan", "data-colwidth")
        .addAttributes("th", "colspan", "rowspan", "data-colwidth")
        .addAttributes("p", "class")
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
    // A validation base lets Jsoup check relative links against the protocol
    // allowlist. preserveRelativeLinks keeps the authored path in the output.
    String cleaned = Jsoup.clean(html, "https://cms.invalid/", safelist, new Document.OutputSettings()
        .prettyPrint(false));
    Document document = Jsoup.parseBodyFragment(cleaned);
    for (Element element : document.body().getAllElements()) {
      java.util.Set<String> classes = new java.util.LinkedHashSet<>();
      if (element.normalName().equals("img")) {
        for (String name : element.classNames()) {
          if (name.matches("cms-image(?:-(?:left|right|block|width-(?:small|medium|large|full)))?")) classes.add(name);
        }
        if (!element.attr("data-cms-asset-id").matches("[1-9][0-9]*")) element.removeAttr("data-cms-asset-id");
      } else if (element.normalName().equals("p") && element.hasClass("cms-image-clear")) {
        classes.add("cms-image-clear");
      }
      element.removeAttr("class");
      if (!classes.isEmpty()) element.attr("class", String.join(" ", classes));
      String style = element.attr("style");
      element.removeAttr("style");
      StringBuilder safeStyle = new StringBuilder();
      Matcher textAlign = SAFE_TEXT_ALIGN.matcher(style);
      if (textAlign.find()) {
        safeStyle.append("text-align: ").append(textAlign.group(1));
      }
      if (!"span".equals(element.normalName())) {
        if (safeStyle.length() > 0) element.attr("style", safeStyle.toString());
        continue;
      }
      Matcher color = SAFE_COLOR.matcher(style);
      if (color.find()) {
        if (safeStyle.length() > 0) safeStyle.append("; ");
        safeStyle.append("color: ").append(color.group(1));
      }
      if (safeStyle.length() > 0) element.attr("style", safeStyle.toString());
    }
    return document.body().html();
  }
}
