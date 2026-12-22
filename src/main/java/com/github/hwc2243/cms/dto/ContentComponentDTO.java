package com.github.hwc2243.cms.dto;

import com.github.hwc2243.cms.dto.base.BaseContentComponentDTO;

public class ContentComponentDTO extends BaseContentComponentDTO
{
  private static final long serialVersionUID = 1L;

  public ContentComponentDTO () {
  }
  
  public ContentComponentDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseContentComponentDTO.Builder {
    public ContentComponentDTO build() {
      return new ContentComponentDTO(this);
    }
  }
}
