package com.github.hwc2243.cms.service;

import java.util.Set;
import org.springframework.stereotype.Component;
import org.thymeleaf.dialect.AbstractProcessorDialect;
import org.thymeleaf.processor.IProcessor;

@Component
public class CmsDialect extends AbstractProcessorDialect {

  public CmsDialect(CmsAssetTagProcessor assetTagProcessor) {
    super("CMS", "cms", 1000);
    this.assetTagProcessor = assetTagProcessor;
  }

  private final CmsAssetTagProcessor assetTagProcessor;

  @Override
  public Set<IProcessor> getProcessors(String dialectPrefix) {
    return Set.of(assetTagProcessor);
  }
}
