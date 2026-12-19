package com.github.hwc2243.cms.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.github.hwc2243.cms.dto.AssetDTO;
import com.github.hwc2243.cms.model.AssetAssetType;
import com.github.hwc2243.cms.model.AssetStatus;
import com.github.hwc2243.cms.model.base.BaseAsset;
import com.github.hwc2243.cms.model.base.Multitenant;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseAssetDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected String name = null;
  
  protected String description = null;
  
  protected AssetAssetType assetType = null;
  
  protected AssetStatus status = null;
  
  protected Long documentId = null;
  
  protected String externalUrl = null;
  
  protected String externalId = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime createdAt = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime updatedAt = null;
  
  protected String createdBy = null;
  
  protected String updatedBy = null;
  
  protected Long organizationId = null;
  

  protected BaseAssetDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseAssetDTO (Builder builder)
  {
    this.id = builder.id;
    this.name = builder.name;
    this.description = builder.description;
    this.assetType = builder.assetType;
    this.status = builder.status;
    this.documentId = builder.documentId;
    this.externalUrl = builder.externalUrl;
    this.externalId = builder.externalId;
    this.createdAt = builder.createdAt;
    this.updatedAt = builder.updatedAt;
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


  public String getName ()
  {
    return this.name;
  }
  
  public void setName (String name)
  {
    this.name = name;
  }
  

  public String getDescription ()
  {
    return this.description;
  }
  
  public void setDescription (String description)
  {
    this.description = description;
  }
  

  public AssetAssetType getAssetType ()
  {
    return this.assetType;
  }
  
  public void setAssetType (AssetAssetType assetType)
  {
    this.assetType = assetType;
  }

  public AssetStatus getStatus ()
  {
    return this.status;
  }
  
  public void setStatus (AssetStatus status)
  {
    this.status = status;
  }

  public Long getDocumentId ()
  {
    return this.documentId;
  }
  
  public void setDocumentId (Long documentId)
  {
    this.documentId = documentId;
  }
  

  public String getExternalUrl ()
  {
    return this.externalUrl;
  }
  
  public void setExternalUrl (String externalUrl)
  {
    this.externalUrl = externalUrl;
  }
  

  public String getExternalId ()
  {
    return this.externalId;
  }
  
  public void setExternalId (String externalId)
  {
    this.externalId = externalId;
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
			
		BaseAssetDTO other = (BaseAssetDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private String name = null;
  
  private String description = null;
  
  private AssetAssetType assetType = null;
  
  private AssetStatus status = null;
  
  private Long documentId = null;
  
  private String externalUrl = null;
  
  private String externalId = null;
  
  private LocalDateTime createdAt = null;
  
  private LocalDateTime updatedAt = null;
  
  private String createdBy = null;
  
  private String updatedBy = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder description(String description) {
      this.description = description;
      return this;
    }

    public Builder assetType(AssetAssetType assetType) {
      this.assetType = assetType;
      return this;
    }

    public Builder status(AssetStatus status) {
      this.status = status;
      return this;
    }

    public Builder documentId(Long documentId) {
      this.documentId = documentId;
      return this;
    }

    public Builder externalUrl(String externalUrl) {
      this.externalUrl = externalUrl;
      return this;
    }

    public Builder externalId(String externalId) {
      this.externalId = externalId;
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
    public abstract AssetDTO build();
  }
}
