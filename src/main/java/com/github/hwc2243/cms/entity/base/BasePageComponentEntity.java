package com.github.hwc2243.cms.entity.base;


import com.github.hwc2243.cms.entity.ContentComponentEntity;
import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.model.base.BasePageComponent;
import com.github.hwc2243.cms.model.base.Multitenant;
import com.github.hwc2243.cms.model.PageComponent;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentContentState;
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
import java.util.List;
import java.util.Objects;
import java.util.Set;

@MappedSuperclass
public abstract class BasePageComponentEntity extends AbstractBaseEntity
    implements BasePageComponent<PageEntity, ContentComponentEntity>, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  protected Integer sortOrder = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected PageComponentBlockType blockType = null;
  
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
  protected Boolean visible = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected PageComponentContentState contentState = null;
  
  @Column
  protected Long organizationId = null;
  

  @ManyToOne
  @JoinColumn(name= "pageId", nullable=true)
  protected PageEntity page;

  @ManyToOne
  @JoinColumn(name= "contentComponentId", nullable=true)
  protected ContentComponentEntity contentComponent;

  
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
  

  public PageEntity getPage ()
  {
    return this.page;
  }
  
  public void setPage (PageEntity page)
  {
    this.page = page;
  }


  public ContentComponentEntity getContentComponent ()
  {
    return this.contentComponent;
  }
  
  public void setContentComponent (ContentComponentEntity contentComponent)
  {
    this.contentComponent = contentComponent;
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
			
		BasePageComponentEntity other = (BasePageComponentEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
