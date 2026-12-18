package com.github.hwc2243.cms.dto;

import com.github.hwc2243.cms.dto.base.BaseAssetDTO;

public class AssetDTO extends BaseAssetDTO
{
  private static final long serialVersionUID = 1L;

  public AssetDTO () {
  }
  
  public AssetDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseAssetDTO.Builder {
    public AssetDTO build() {
      return new AssetDTO(this);
    }
  }
}
