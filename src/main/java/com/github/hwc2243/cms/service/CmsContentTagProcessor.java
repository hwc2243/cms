package com.github.hwc2243.cms.service;

import java.util.Locale;
import java.util.Map;
import com.github.hwc2243.cms.controller.CmsAdminAccessDeniedException;
import com.github.hwc2243.cms.controller.CmsAdminAction;
import com.github.hwc2243.cms.controller.CmsAdminAuthorization;
import org.springframework.beans.factory.annotation.Value;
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
  private final CmsAdminAuthorization authorization;
  private final String adminComponentsPath;

  public CmsContentTagProcessor(ContentComponentManagementService componentService,
      CmsAdminAuthorization authorization,
      @Value("${cms.adminComponentsPath:/admin/components}") String adminComponentsPath) {
    super(TemplateMode.HTML, "cms", "content", true, null, false, PRECEDENCE);
    this.componentService = componentService;
    this.authorization = authorization;
    this.adminComponentsPath = adminComponentsPath.replaceAll("/+$", "");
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
      structureHandler.replaceWith(render(component, context), false);
    } catch (ServiceException ex) {
      structureHandler.removeElement();
    }
  }

  private boolean canEdit(RenderedContentComponent component) {
    try {
      authorization.require(CmsAdminAction.MANAGE_CONTENT_COMPONENTS, component.id());
      return true;
    } catch (CmsAdminAccessDeniedException ex) {
      return false;
    }
  }

  private String render(RenderedContentComponent component, ITemplateContext context) {
    boolean editable = canEdit(component);
    StringBuilder markup = new StringBuilder("<section class=\"cms-content-component cms-content-component-")
        .append(component.blockType() == null ? "content" : component.blockType().name().toLowerCase(Locale.ROOT));
    if (editable) markup.append(" cms-content-editable");
    markup.append("\"");
    if (editable) markup.append(" tabindex=\"0\"");
    markup.append(">");
    markup.append("<link rel=\"stylesheet\" href=\"")
        .append(escape(context.buildLink("/css/cms-content-media.css", Map.of()))).append("\">");
    if (editable) {
      // Include the editor affordance's stylesheet independently of the host's layout.
      markup.append("<link rel=\"stylesheet\" href=\"")
          .append(escape(context.buildLink("/css/cms-content-edit.css", Map.of())))
          .append("\">")
          .append("<a class=\"cms-content-edit-action\" href=\"")
          .append(escape(context.buildLink(adminComponentsPath + "/" + component.id(), Map.of())))
          .append("\" aria-label=\"Edit content component: ")
          .append(escape(component.key()))
          .append("\" title=\"Edit shared content; changes apply wherever this component is used\">")
          .append("<svg width=\"14\" height=\"14\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" aria-hidden=\"true\"><path d=\"m16 3 5 5L8 21H3v-5Z\"/><path d=\"m14 5 5 5\"/></svg> Edit</a>");
    }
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
