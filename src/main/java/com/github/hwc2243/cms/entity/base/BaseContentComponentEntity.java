package com.github.hwc2243.cms.entity.base;


import com.github.hwc2243.cms.model.base.BaseContentComponent;
import com.github.hwc2243.cms.model.base.Multitenant;
import com.github.hwc2243.cms.model.ContentComponent;
import com.github.hwc2243.cms.model.ContentComponentBlockType;
import com.github.hwc2243.cms.model.ContentComponentStatus;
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
public abstract class BaseContentComponentEntity extends AbstractBaseEntity
    implements BaseContentComponent, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  protected String componentKey = null;
  
  @Column
  protected String title = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected ContentComponentBlockType blockType = null;
  
  @Column
  protected String heading = null;
  
  @Column(columnDefinition = "text")
  protected String body = null;
  
  @Column
  protected Long primaryAssetId = null;
  
  @Column(columnDefinition = "text")
  protected String secondaryAssetIds = null;
  
  @Column(columnDefinition = "text")
  protected String metadataJson = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected ContentComponentStatus status = null;
  
  @Column
  protected Integer version = null;
  
  @Column
  protected LocalDateTime createdAt = null;
  
  @Column
  protected LocalDateTime updatedAt = null;
  
  @Column
  protected LocalDateTime publishedAt = null;
  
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
			
		BaseContentComponentEntity other = (BaseContentComponentEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
