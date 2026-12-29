package com.github.hwc2243.cms.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.model.base.BasePage;
import com.github.hwc2243.cms.model.base.Multitenant;
import com.github.hwc2243.cms.model.PageStatus;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BasePageDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected String slug = null;
  
  protected String title = null;
  
  protected String summary = null;
  
  protected String seoTitle = null;
  
  protected String metaDescription = null;
  
  protected String draftTitle = null;
  
  protected String draftSummary = null;
  
  protected String draftSeoTitle = null;
  
  protected String draftMetaDescription = null;
  
  protected Boolean draftMetadata = null;
  
  protected Integer sortOrder = null;
  
  protected PageStatus status = null;
  
  protected Integer version = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime publishedAt = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime createdAt = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime updatedAt = null;
  
  protected String createdBy = null;
  
  protected String updatedBy = null;
  
  protected Long organizationId = null;
  
  protected Long parentPageId;


  protected BasePageDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BasePageDTO (Builder builder)
  {
    this.id = builder.id;
    this.slug = builder.slug;
    this.title = builder.title;
    this.summary = builder.summary;
    this.seoTitle = builder.seoTitle;
    this.metaDescription = builder.metaDescription;
    this.draftTitle = builder.draftTitle;
    this.draftSummary = builder.draftSummary;
    this.draftSeoTitle = builder.draftSeoTitle;
    this.draftMetaDescription = builder.draftMetaDescription;
    this.draftMetadata = builder.draftMetadata;
    this.sortOrder = builder.sortOrder;
    this.status = builder.status;
    this.version = builder.version;
    this.publishedAt = builder.publishedAt;
    this.createdAt = builder.createdAt;
    this.updatedAt = builder.updatedAt;
    this.createdBy = builder.createdBy;
    this.updatedBy = builder.updatedBy;
    this.organizationId = builder.organizationId;
    this.parentPageId = builder.parentPageId;
  }

  public Long getId ()
  {
    return this.id;
  }
  
  public void setId (Long id)
  {
    this.id = id;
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
  

  public Long getParentPageId ()
  {
    return this.parentPageId;
  }

  public void setParentPageId (Long parentPageId)
  {
    this.parentPageId = parentPageId;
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
			
		BasePageDTO other = (BasePageDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private String slug = null;
  
  private String title = null;
  
  private String summary = null;
  
  private String seoTitle = null;
  
  private String metaDescription = null;
  
  private String draftTitle = null;
  
  private String draftSummary = null;
  
  private String draftSeoTitle = null;
  
  private String draftMetaDescription = null;
  
  private Boolean draftMetadata = null;
  
  private Integer sortOrder = null;
  
  private PageStatus status = null;
  
  private Integer version = null;
  
  private LocalDateTime publishedAt = null;
  
  private LocalDateTime createdAt = null;
  
  private LocalDateTime updatedAt = null;
  
  private String createdBy = null;
  
  private String updatedBy = null;
  
  private Long organizationId = null;
  

    private Long parentPageId = null;

    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder slug(String slug) {
      this.slug = slug;
      return this;
    }

    public Builder title(String title) {
      this.title = title;
      return this;
    }

    public Builder summary(String summary) {
      this.summary = summary;
      return this;
    }

    public Builder seoTitle(String seoTitle) {
      this.seoTitle = seoTitle;
      return this;
    }

    public Builder metaDescription(String metaDescription) {
      this.metaDescription = metaDescription;
      return this;
    }

    public Builder draftTitle(String draftTitle) {
      this.draftTitle = draftTitle;
      return this;
    }

    public Builder draftSummary(String draftSummary) {
      this.draftSummary = draftSummary;
      return this;
    }

    public Builder draftSeoTitle(String draftSeoTitle) {
      this.draftSeoTitle = draftSeoTitle;
      return this;
    }

    public Builder draftMetaDescription(String draftMetaDescription) {
      this.draftMetaDescription = draftMetaDescription;
      return this;
    }

    public Builder draftMetadata(Boolean draftMetadata) {
      this.draftMetadata = draftMetadata;
      return this;
    }

    public Builder sortOrder(Integer sortOrder) {
      this.sortOrder = sortOrder;
      return this;
    }

    public Builder status(PageStatus status) {
      this.status = status;
      return this;
    }

    public Builder version(Integer version) {
      this.version = version;
      return this;
    }

    public Builder publishedAt(LocalDateTime publishedAt) {
      this.publishedAt = publishedAt;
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

    public Builder parentPageId (Long parentPageId) {
      this.parentPageId = parentPageId;
      return this;
    }
    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract PageDTO build();
  }
}
