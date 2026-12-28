package com.github.hwc2243.cms.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.springframework.stereotype.Service;

/** Converts editor formats; rich-only presentation is intentionally omitted from Markdown. */
@Service
public class ContentFormatConverter {
  private final ContentRenderer renderer;

  public ContentFormatConverter(ContentRenderer renderer) { this.renderer = renderer; }

  public String convert(String source, String from, String to) {
    String value = source == null ? "" : source;
    if ("MARKDOWN".equals(from)) return "MARKDOWN".equals(to) ? value : renderer.markdown(value);
    String html = renderer.richText(value);
    if (!"MARKDOWN".equals(to)) return html;
    return children(Jsoup.parseBodyFragment(html).body()).strip();
  }

  private String children(Node node) {
    StringBuilder result = new StringBuilder();
    for (Node child : node.childNodes()) result.append(markdown(child));
    return result.toString();
  }

  private String markdown(Node node) {
    if (node instanceof TextNode text) return escape(text.getWholeText());
    if (!(node instanceof Element element)) return "";
    String content = children(element);
    String tag = element.normalName();
    if (tag.matches("h[1-6]")) return "#".repeat(Integer.parseInt(tag.substring(1))) + " " + content.strip() + "\n\n";
    return switch (tag) {
      case "strong", "b" -> "**" + content + "**";
      case "em", "i" -> "*" + content + "*";
      case "p" -> element.hasClass("cms-image-clear") ? "\n\n" : content + "\n\n";
      case "div" -> content + "\n\n";
      case "br" -> "  \n";
      case "a" -> element.hasAttr("href") ? "[" + content + "](" + destination(element.attr("href")) + ")" : content;
      case "img" -> element.hasAttr("src") ? "![" + escape(element.attr("alt")) + "](" + destination(element.attr("src")) + ")\n\n" : "";
      case "pre" -> {
        String code = element.wholeText();
        String fence = "```";
        while (code.contains(fence)) fence += "`";
        yield fence + "\n" + code.stripTrailing() + "\n" + fence + "\n\n";
      }
      case "code" -> {
        String code = element.wholeText();
        String fence = "`";
        while (code.contains(fence)) fence += "`";
        yield fence + " " + code + " " + fence;
      }
      case "blockquote" -> "> " + content.strip().replace("\n", "\n> ") + "\n\n";
      case "ul", "ol" -> list(element);
      case "hr" -> "---\n\n";
      default -> content;
    };
  }

  private String list(Element list) {
    StringBuilder result = new StringBuilder();
    int number = 1;
    for (Element item : list.children()) {
      if (!item.normalName().equals("li")) continue;
      String prefix = list.normalName().equals("ol") ? number++ + ". " : "- ";
      StringBuilder value = new StringBuilder();
      for (Node child : item.childNodes()) {
        if (child instanceof Element nested && (nested.normalName().equals("ul") || nested.normalName().equals("ol"))) value.append("\n");
        value.append(markdown(child));
      }
      result.append(prefix).append(value.toString().strip().replace("\n", "\n" + " ".repeat(prefix.length()))).append("\n");
    }
    return result + "\n";
  }

  private String destination(String url) {
    return "<" + url.replace("<", "%3C").replace(">", "%3E").replace("\n", "%0A").replace("\r", "%0D") + ">";
  }

  private String escape(String text) {
    return text.replaceAll("([\\\\`*_{}\\[\\]<>#+.!~-])", "\\\\$1");
  }
}
