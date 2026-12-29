package com.github.hwc2243.cms.model.base;

import com.github.hwc2243.cms.model.Page;
import com.github.hwc2243.cms.model.PageStatus;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BasePage<PAGE>
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public String getSlug ();
  public void setSlug (String slug);
  

  public String getTitle ();
  public void setTitle (String title);
  

  public String getSummary ();
  public void setSummary (String summary);
  

  public String getSeoTitle ();
  public void setSeoTitle (String seoTitle);
  

  public String getMetaDescription ();
  public void setMetaDescription (String metaDescription);
  

  public String getDraftTitle ();
  public void setDraftTitle (String draftTitle);
  

  public String getDraftSummary ();
  public void setDraftSummary (String draftSummary);
  

  public String getDraftSeoTitle ();
  public void setDraftSeoTitle (String draftSeoTitle);
  

  public String getDraftMetaDescription ();
  public void setDraftMetaDescription (String draftMetaDescription);
  

  public Boolean getDraftMetadata ();
  public void setDraftMetadata (Boolean draftMetadata);
  

  public Integer getSortOrder ();
  public void setSortOrder (Integer sortOrder);
  

  public PageStatus getStatus ();
  public void setStatus (PageStatus status);
  

  public Integer getVersion ();
  public void setVersion (Integer version);
  

  public LocalDateTime getPublishedAt ();
  public void setPublishedAt (LocalDateTime publishedAt);
  

  public LocalDateTime getCreatedAt ();
  public void setCreatedAt (LocalDateTime createdAt);
  

  public LocalDateTime getUpdatedAt ();
  public void setUpdatedAt (LocalDateTime updatedAt);
  

  public String getCreatedBy ();
  public void setCreatedBy (String createdBy);
  

  public String getUpdatedBy ();
  public void setUpdatedBy (String updatedBy);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

  public PAGE getParentPage ();
  public void setParentPage (PAGE parentPage);
  

}
