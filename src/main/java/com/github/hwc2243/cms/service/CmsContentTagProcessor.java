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

/** Renders a published standalone component with {@code <cms:content key="..." />}. */
@Component
public class CmsContentTagProcessor extends AbstractElementTagProcessor {

  private static final int PRECEDENCE = 1000;
  private final ContentComponentManagementService componentService;

  public CmsContentTagProcessor(ContentComponentManagementService componentService) {
    super(TemplateMode.HTML, "cms", "content", true, null, false, PRECEDENCE);
    this.componentService = componentService;
  }

  @Override
  protected void doProcess(
      ITemplateContext context,
      IProcessableElementTag tag,
      IElementTagStructureHandler structureHandler) {
    try {
      String key = textValue(context, tag.getAttributeValue("key"));
      RenderedContentComponent component = componentService.getPublished(key);
      if (component == null) {
        structureHandler.removeElement();
        return;
      }
      structureHandler.replaceWith(render(component), false);
    } catch (ServiceException ex) {
      structureHandler.removeElement();
    }
  }

  private String render(RenderedContentComponent component) {
    StringBuilder markup = new StringBuilder("<section class=\"cms-content-component cms-content-component-")
        .append(component.blockType() == null ? "content" : component.blockType().name().toLowerCase(Locale.ROOT))
        .append("\">");
    if (component.heading() != null && !component.heading().isBlank()) {
      markup.append("<h2>").append(escape(component.heading())).append("</h2>");
    }
    if (component.primaryAsset() != null) {
      ResolvedCmsAsset asset = component.primaryAsset();
      if (asset.assetType() == com.github.hwc2243.cms.model.AssetAssetType.YOUTUBE_VIDEO
          && asset.embedUrl() != null) {
        markup.append("<div class=\"cms-content-component-video\"><iframe src=\"")
            .append(escape(asset.embedUrl())).append("\" title=\"")
            .append(escape(asset.name())).append("\" loading=\"lazy\" allowfullscreen></iframe></div>");
      } else if (asset.url() != null && asset.contentType() != null
          && asset.contentType().toLowerCase(Locale.ROOT).startsWith("image/")) {
        markup.append("<img src=\"").append(escape(asset.url())).append("\" alt=\"")
            .append(escape(asset.name())).append("\" />");
      }
    }
    markup.append(component.html() == null ? "" : component.html()).append("</section>");
    return markup.toString();
  }

  private Object evaluate(ITemplateContext context, String value) {
    if (value == null) return null;
    if (value.startsWith("${") || value.startsWith("*{")) {
      return StandardExpressions.getExpressionParser(context.getConfiguration())
          .parseExpression(context, value).execute(context);
    }
    return value;
  }

  private String textValue(ITemplateContext context, String value) {
    Object evaluated = evaluate(context, value);
    return evaluated == null ? null : evaluated.toString();
  }

  private String escape(String value) {
    return HtmlUtils.htmlEscape(value == null ? "" : value);
  }
}
