package com.github.hwc2243.cms.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.github.hwc2243.cms.dto.ContentComponentDTO;
import com.github.hwc2243.cms.dto.PageComponentDTO;
import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.model.base.BasePageComponent;
import com.github.hwc2243.cms.model.base.Multitenant;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentContentState;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BasePageComponentDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected Integer sortOrder = null;
  
  protected PageComponentBlockType blockType = null;
  
  protected String heading = null;
  
  protected String body = null;
  
  protected Long primaryAssetId = null;
  
  protected String secondaryAssetIds = null;
  
  protected String metadataJson = null;
  
  protected Boolean visible = null;
  
  protected PageComponentContentState contentState = null;
  
  protected Long organizationId = null;
  
  protected Long pageId;

  protected Long contentComponentId;


  protected BasePageComponentDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BasePageComponentDTO (Builder builder)
  {
    this.id = builder.id;
    this.sortOrder = builder.sortOrder;
    this.blockType = builder.blockType;
    this.heading = builder.heading;
    this.body = builder.body;
    this.primaryAssetId = builder.primaryAssetId;
    this.secondaryAssetIds = builder.secondaryAssetIds;
    this.metadataJson = builder.metadataJson;
    this.visible = builder.visible;
    this.contentState = builder.contentState;
    this.organizationId = builder.organizationId;
    this.pageId = builder.pageId;
    this.contentComponentId = builder.contentComponentId;
  }

  public Long getId ()
  {
    return this.id;
  }
  
  public void setId (Long id)
  {
    this.id = id;
  }


  public Integer getSortOrder ()
  {
    return this.sortOrder;
  }
  
  public void setSortOrder (Integer sortOrder)
  {
    this.sortOrder = sortOrder;
  }
  

  public PageComponentBlockType getBlockType ()
  {
    return this.blockType;
  }
  
  public void setBlockType (PageComponentBlockType blockType)
  {
    this.blockType = blockType;
  }

  public String getHeading ()
  {
    return this.heading;
  }
  
  public void setHeading (String heading)
  {
    this.heading = heading;
  }
  

  public String getBody ()
  {
    return this.body;
  }
  
  public void setBody (String body)
  {
    this.body = body;
  }
  

  public Long getPrimaryAssetId ()
  {
    return this.primaryAssetId;
  }
  
  public void setPrimaryAssetId (Long primaryAssetId)
  {
    this.primaryAssetId = primaryAssetId;
  }
  

  public String getSecondaryAssetIds ()
  {
    return this.secondaryAssetIds;
  }
  
  public void setSecondaryAssetIds (String secondaryAssetIds)
  {
    this.secondaryAssetIds = secondaryAssetIds;
  }
  

  public String getMetadataJson ()
  {
    return this.metadataJson;
  }
  
  public void setMetadataJson (String metadataJson)
  {
    this.metadataJson = metadataJson;
  }
  

  public Boolean getVisible ()
  {
    return this.visible;
  }
  
  public void setVisible (Boolean visible)
  {
    this.visible = visible;
  }
  

  public PageComponentContentState getContentState ()
  {
    return this.contentState;
  }
  
  public void setContentState (PageComponentContentState contentState)
  {
    this.contentState = contentState;
  }

  public Long getOrganizationId ()
  {
    return this.organizationId;
  }
  
  public void setOrganizationId (Long organizationId)
  {
    this.organizationId = organizationId;
  }
  

  public Long getPageId ()
  {
    return this.pageId;
  }

  public void setPageId (Long pageId)
  {
    this.pageId = pageId;
  }

  public Long getContentComponentId ()
  {
    return this.contentComponentId;
  }

  public void setContentComponentId (Long contentComponentId)
  {
    this.contentComponentId = contentComponentId;
  }


    @Override
	public int hashCode() {
		return Objects.hash(id);
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
			
		BasePageComponentDTO other = (BasePageComponentDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private Integer sortOrder = null;
  
  private PageComponentBlockType blockType = null;
  
  private String heading = null;
  
  private String body = null;
  
  private Long primaryAssetId = null;
  
  private String secondaryAssetIds = null;
  
  private String metadataJson = null;
  
  private Boolean visible = null;
  
  private PageComponentContentState contentState = null;
  
  private Long organizationId = null;
  

    private Long pageId = null;
    private Long contentComponentId = null;

    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder sortOrder(Integer sortOrder) {
      this.sortOrder = sortOrder;
      return this;
    }

    public Builder blockType(PageComponentBlockType blockType) {
      this.blockType = blockType;
      return this;
    }

    public Builder heading(String heading) {
      this.heading = heading;
      return this;
    }

    public Builder body(String body) {
      this.body = body;
      return this;
    }

    public Builder primaryAssetId(Long primaryAssetId) {
      this.primaryAssetId = primaryAssetId;
      return this;
    }

    public Builder secondaryAssetIds(String secondaryAssetIds) {
      this.secondaryAssetIds = secondaryAssetIds;
      return this;
    }

    public Builder metadataJson(String metadataJson) {
      this.metadataJson = metadataJson;
      return this;
    }

    public Builder visible(Boolean visible) {
      this.visible = visible;
      return this;
    }

    public Builder contentState(PageComponentContentState contentState) {
      this.contentState = contentState;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    public Builder pageId (Long pageId) {
      this.pageId = pageId;
      return this;
    }
    public Builder contentComponentId (Long contentComponentId) {
      this.contentComponentId = contentComponentId;
      return this;
    }
    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract PageComponentDTO build();
  }
}
