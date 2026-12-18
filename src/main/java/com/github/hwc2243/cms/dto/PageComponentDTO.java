package com.github.hwc2243.cms.dto;

import com.github.hwc2243.cms.dto.base.BasePageComponentDTO;

public class PageComponentDTO extends BasePageComponentDTO
{
  private static final long serialVersionUID = 1L;

  public PageComponentDTO () {
  }
  
  public PageComponentDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BasePageComponentDTO.Builder {
    public PageComponentDTO build() {
      return new PageComponentDTO(this);
    }
  }
}
