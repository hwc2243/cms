package com.github.hwc2243.cms.entity.base;


import com.github.hwc2243.cms.model.Asset;
import com.github.hwc2243.cms.model.AssetAssetType;
import com.github.hwc2243.cms.model.AssetStatus;
import com.github.hwc2243.cms.model.base.BaseAsset;
import com.github.hwc2243.cms.model.base.Multitenant;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@MappedSuperclass
public abstract class BaseAssetEntity extends AbstractBaseEntity
    implements BaseAsset, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  protected String name = null;
  
  @Column
  protected String description = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected AssetAssetType assetType = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected AssetStatus status = null;
  
  @Column
  protected Long documentId = null;
  
  @Column
  protected String externalUrl = null;
  
  @Column
  protected String externalId = null;
  
  @Column
  protected LocalDateTime createdAt = null;
  
  @Column
  protected LocalDateTime updatedAt = null;
  
  @Column
  protected String createdBy = null;
  
  @Column
  protected String updatedBy = null;
  
  @Column
  protected Long organizationId = null;
  

  
  public Long getId ()
  {
    return this.id;
  }
  
  public void setId (Long id)
  {
    this.id = id;
  }

  public Object getKey ()
  {
    return this.id;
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
		return Objects.hash(this.getId());
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
			
		BaseAssetEntity other = (BaseAssetEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
