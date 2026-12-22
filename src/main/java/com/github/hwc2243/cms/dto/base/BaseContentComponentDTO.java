package com.github.hwc2243.cms.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.github.hwc2243.cms.dto.ContentComponentDTO;
import com.github.hwc2243.cms.model.base.BaseContentComponent;
import com.github.hwc2243.cms.model.base.Multitenant;
import com.github.hwc2243.cms.model.ContentComponentBlockType;
import com.github.hwc2243.cms.model.ContentComponentStatus;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseContentComponentDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected String componentKey = null;
  
  protected String title = null;
  
  protected ContentComponentBlockType blockType = null;
  
  protected String heading = null;
  
  protected String body = null;
  
  protected Long primaryAssetId = null;
  
  protected String secondaryAssetIds = null;
  
  protected String metadataJson = null;
  
  protected ContentComponentStatus status = null;
  
  protected Integer version = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime createdAt = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime updatedAt = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime publishedAt = null;
  
  protected String createdBy = null;
  
  protected String updatedBy = null;
  
  protected Long organizationId = null;
  

  protected BaseContentComponentDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseContentComponentDTO (Builder builder)
  {
    this.id = builder.id;
    this.componentKey = builder.componentKey;
    this.title = builder.title;
    this.blockType = builder.blockType;
    this.heading = builder.heading;
    this.body = builder.body;
    this.primaryAssetId = builder.primaryAssetId;
    this.secondaryAssetIds = builder.secondaryAssetIds;
    this.metadataJson = builder.metadataJson;
    this.status = builder.status;
    this.version = builder.version;
    this.createdAt = builder.createdAt;
    this.updatedAt = builder.updatedAt;
    this.publishedAt = builder.publishedAt;
    this.createdBy = builder.createdBy;
    this.updatedBy = builder.updatedBy;
    this.organizationId = builder.organizationId;
  }

  public Long getId ()
  {
    return this.id;
  }
  
  public void setId (Long id)
  {
    this.id = id;
  }


  public String getComponentKey ()
  {
    return this.componentKey;
  }
  
  public void setComponentKey (String componentKey)
  {
    this.componentKey = componentKey;
  }
  

  public String getTitle ()
  {
    return this.title;
  }
  
  public void setTitle (String title)
  {
    this.title = title;
  }
  

  public ContentComponentBlockType getBlockType ()
  {
    return this.blockType;
  }
  
  public void setBlockType (ContentComponentBlockType blockType)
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
  

  public ContentComponentStatus getStatus ()
  {
    return this.status;
  }
  
  public void setStatus (ContentComponentStatus status)
  {
    this.status = status;
  }

  public Integer getVersion ()
  {
    return this.version;
  }
  
  public void setVersion (Integer version)
  {
    this.version = version;
  }
  

  public LocalDateTime getCreatedAt ()
  {
    return this.createdAt;
  }
  
  public void setCreatedAt (LocalDateTime createdAt)
  {
    this.createdAt = createdAt;
  }
  

  public LocalDateTime getUpdatedAt ()
  {
    return this.updatedAt;
  }
  
  public void setUpdatedAt (LocalDateTime updatedAt)
  {
    this.updatedAt = updatedAt;
  }
  

  public LocalDateTime getPublishedAt ()
  {
    return this.publishedAt;
  }
  
  public void setPublishedAt (LocalDateTime publishedAt)
  {
    this.publishedAt = publishedAt;
  }
  

  public String getCreatedBy ()
  {
    return this.createdBy;
  }
  
  public void setCreatedBy (String createdBy)
  {
    this.createdBy = createdBy;
  }
  

  public String getUpdatedBy ()
  {
    return this.updatedBy;
  }
  
  public void setUpdatedBy (String updatedBy)
  {
    this.updatedBy = updatedBy;
  }
  

  public Long getOrganizationId ()
  {
    return this.organizationId;
  }
  
  public void setOrganizationId (Long organizationId)
  {
    this.organizationId = organizationId;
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
			
		BaseContentComponentDTO other = (BaseContentComponentDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private String componentKey = null;
  
  private String title = null;
  
  private ContentComponentBlockType blockType = null;
  
  private String heading = null;
  
  private String body = null;
  
  private Long primaryAssetId = null;
  
  private String secondaryAssetIds = null;
  
  private String metadataJson = null;
  
  private ContentComponentStatus status = null;
  
  private Integer version = null;
  
  private LocalDateTime createdAt = null;
  
  private LocalDateTime updatedAt = null;
  
  private LocalDateTime publishedAt = null;
  
  private String createdBy = null;
  
  private String updatedBy = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder componentKey(String componentKey) {
      this.componentKey = componentKey;
      return this;
    }

    public Builder title(String title) {
      this.title = title;
      return this;
    }

    public Builder blockType(ContentComponentBlockType blockType) {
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

    public Builder status(ContentComponentStatus status) {
      this.status = status;
      return this;
    }

    public Builder version(Integer version) {
      this.version = version;
      return this;
    }

    public Builder createdAt(LocalDateTime createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder updatedAt(LocalDateTime updatedAt) {
      this.updatedAt = updatedAt;
      return this;
    }

    public Builder publishedAt(LocalDateTime publishedAt) {
      this.publishedAt = publishedAt;
      return this;
    }

    public Builder createdBy(String createdBy) {
      this.createdBy = createdBy;
      return this;
    }

    public Builder updatedBy(String updatedBy) {
      this.updatedBy = updatedBy;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract ContentComponentDTO build();
  }
}
