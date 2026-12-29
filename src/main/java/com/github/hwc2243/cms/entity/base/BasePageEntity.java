package com.github.hwc2243.cms.entity.base;


import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.model.base.BasePage;
import com.github.hwc2243.cms.model.base.Multitenant;
import com.github.hwc2243.cms.model.Page;
import com.github.hwc2243.cms.model.PageStatus;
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
public abstract class BasePageEntity extends AbstractBaseEntity
    implements BasePage<PageEntity>, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  protected String slug = null;
  
  @Column
  protected String title = null;
  
  @Column
  protected String summary = null;
  
  @Column
  protected String seoTitle = null;
  
  @Column(columnDefinition = "text")
  protected String metaDescription = null;
  
  @Column
  protected String draftTitle = null;
  
  @Column
  protected String draftSummary = null;
  
  @Column
  protected String draftSeoTitle = null;
  
  @Column(columnDefinition = "text")
  protected String draftMetaDescription = null;
  
  @Column
  protected Boolean draftMetadata = null;
  
  @Column
  protected Integer sortOrder = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected PageStatus status = null;
  
  @Column
  protected Integer version = null;
  
  @Column
  protected LocalDateTime publishedAt = null;
  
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
  

  @ManyToOne
  @JoinColumn(name= "parentPageId", nullable=true)
  protected PageEntity parentPage;

  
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
  

  public String getSlug ()
  {
    return this.slug;
  }
  
  public void setSlug (String slug)
  {
    this.slug = slug;
  }
  

  public String getTitle ()
  {
    return this.title;
  }
  
  public void setTitle (String title)
  {
    this.title = title;
  }
  

  public String getSummary ()
  {
    return this.summary;
  }
  
  public void setSummary (String summary)
  {
    this.summary = summary;
  }
  

  public String getSeoTitle ()
  {
    return this.seoTitle;
  }
  
  public void setSeoTitle (String seoTitle)
  {
    this.seoTitle = seoTitle;
  }
  

  public String getMetaDescription ()
  {
    return this.metaDescription;
  }
  
  public void setMetaDescription (String metaDescription)
  {
    this.metaDescription = metaDescription;
  }
  

  public String getDraftTitle ()
  {
    return this.draftTitle;
  }
  
  public void setDraftTitle (String draftTitle)
  {
    this.draftTitle = draftTitle;
  }
  

  public String getDraftSummary ()
  {
    return this.draftSummary;
  }
  
  public void setDraftSummary (String draftSummary)
  {
    this.draftSummary = draftSummary;
  }
  

  public String getDraftSeoTitle ()
  {
    return this.draftSeoTitle;
  }
  
  public void setDraftSeoTitle (String draftSeoTitle)
  {
    this.draftSeoTitle = draftSeoTitle;
  }
  

  public String getDraftMetaDescription ()
  {
    return this.draftMetaDescription;
  }
  
  public void setDraftMetaDescription (String draftMetaDescription)
  {
    this.draftMetaDescription = draftMetaDescription;
  }
  

  public Boolean getDraftMetadata ()
  {
    return this.draftMetadata;
  }
  
  public void setDraftMetadata (Boolean draftMetadata)
  {
    this.draftMetadata = draftMetadata;
  }
  

  public Integer getSortOrder ()
  {
    return this.sortOrder;
  }
  
  public void setSortOrder (Integer sortOrder)
  {
    this.sortOrder = sortOrder;
  }
  

  public PageStatus getStatus ()
  {
    return this.status;
  }
  
  public void setStatus (PageStatus status)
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
  

  public LocalDateTime getPublishedAt ()
  {
    return this.publishedAt;
  }
  
  public void setPublishedAt (LocalDateTime publishedAt)
  {
    this.publishedAt = publishedAt;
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
  

  public PageEntity getParentPage ()
  {
    return this.parentPage;
  }
  
  public void setParentPage (PageEntity parentPage)
  {
    this.parentPage = parentPage;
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
			
		BasePageEntity other = (BasePageEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
