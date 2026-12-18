package com.github.hwc2243.cms.service;

import java.util.Locale;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;
import org.thymeleaf.context.ITemplateContext;
import org.thymeleaf.model.IProcessableElementTag;
import org.thymeleaf.processor.element.AbstractElementTagProcessor;
import org.thymeleaf.processor.element.IElementTagStructureHandler;
import org.thymeleaf.standard.expression.StandardExpressions;
import org.thymeleaf.templatemode.TemplateMode;

@Component
public class CmsAssetTagProcessor extends AbstractElementTagProcessor {

  private static final int PRECEDENCE = 1000;

  private final CmsAssetService assetService;

  public CmsAssetTagProcessor(CmsAssetService assetService) {
    super(TemplateMode.HTML, "cms", "asset", true, null, false, PRECEDENCE);
    this.assetService = assetService;
  }

  @Override
  protected void doProcess(
      ITemplateContext context,
      IProcessableElementTag tag,
      IElementTagStructureHandler structureHandler) {
    try {
      Long id = longValue(context, tag.getAttributeValue("id"));
      String mode = textValue(context, tag.getAttributeValue("as"));
      ResolvedCmsAsset asset = assetService.resolve(id);
      if (asset == null) {
        structureHandler.removeElement();
        return;
      }
      String markup = render(asset, mode, textValue(context, tag.getAttributeValue("alt")),
          textValue(context, tag.getAttributeValue("title")),
          textValue(context, tag.getAttributeValue("label")));
      if (markup == null) {
        structureHandler.removeElement();
      } else {
        structureHandler.replaceWith(markup, false);
      }
    } catch (ServiceException ex) {
      structureHandler.removeElement();
    }
  }

  private String render(ResolvedCmsAsset asset, String mode, String alt, String title,
      String label) {
    String safeMode = mode == null ? "download" : mode.toLowerCase(Locale.ROOT);
    if (asset.assetType() == com.github.hwc2243.cms.model.AssetAssetType.YOUTUBE_VIDEO
        && "youtube".equals(safeMode)) {
      return "<div class=\"cms-asset cms-asset-youtube\"><iframe src=\""
          + escape(asset.embedUrl()) + "\" title=\"" + escape(value(title, asset.name()))
          + "\" loading=\"lazy\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share\" allowfullscreen></iframe></div>";
    }
    if (asset.assetType() != com.github.hwc2243.cms.model.AssetAssetType.DOCUMENT
        || asset.url() == null) {
      return null;
    }
    if ("image".equals(safeMode) && asset.contentType() != null
        && asset.contentType().toLowerCase(Locale.ROOT).startsWith("image/")) {
      return "<img class=\"cms-asset cms-asset-image\" src=\"" + escape(asset.url())
          + "\" alt=\"" + escape(value(alt, asset.name())) + "\" />";
    }
    if ("pdf".equals(safeMode) && "application/pdf".equalsIgnoreCase(asset.contentType())) {
      return "<iframe class=\"cms-asset cms-asset-pdf\" src=\"" + escape(asset.url())
          + "\" title=\"" + escape(value(title, asset.name())) + "\"></iframe>";
    }
    if ("download".equals(safeMode)) {
      return "<a class=\"cms-asset cms-asset-download\" href=\"" + escape(asset.url())
          + "\">" + escape(value(label, asset.name())) + "</a>";
    }
    return null;
  }

  private Object evaluate(ITemplateContext context, String value) {
    if (value == null) {
      return null;
    }
    if (value.startsWith("${") || value.startsWith("*{")) {
      return StandardExpressions.getExpressionParser(context.getConfiguration())
          .parseExpression(context, value).execute(context);
    }
    return value;
  }

  private Long longValue(ITemplateContext context, String value) {
    Object evaluated = evaluate(context, value);
    return evaluated == null ? null : Long.valueOf(evaluated.toString());
  }

  private String textValue(ITemplateContext context, String value) {
    Object evaluated = evaluate(context, value);
    return evaluated == null ? null : evaluated.toString();
  }

  private String value(String candidate, String fallback) {
    return candidate == null || candidate.isBlank() ? fallback : candidate;
  }

  private String escape(String value) {
    return HtmlUtils.htmlEscape(value == null ? "" : value);
  }
}
