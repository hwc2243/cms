package com.github.hwc2243.cms.dto;

import com.github.hwc2243.cms.dto.base.BasePageDTO;

public class PageDTO extends BasePageDTO
{
  private static final long serialVersionUID = 1L;

  public PageDTO () {
  }
  
  public PageDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BasePageDTO.Builder {
    public PageDTO build() {
      return new PageDTO(this);
    }
  }
}
