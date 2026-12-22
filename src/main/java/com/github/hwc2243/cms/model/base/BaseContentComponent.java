package com.github.hwc2243.cms.model.base;

import com.github.hwc2243.cms.model.ContentComponentBlockType;
import com.github.hwc2243.cms.model.ContentComponentStatus;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BaseContentComponent
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public String getComponentKey ();
  public void setComponentKey (String componentKey);
  

  public String getTitle ();
  public void setTitle (String title);
  

  public ContentComponentBlockType getBlockType ();
  public void setBlockType (ContentComponentBlockType blockType);
  

  public String getHeading ();
  public void setHeading (String heading);
  

  public String getBody ();
  public void setBody (String body);
  

  public Long getPrimaryAssetId ();
  public void setPrimaryAssetId (Long primaryAssetId);
  

  public String getSecondaryAssetIds ();
  public void setSecondaryAssetIds (String secondaryAssetIds);
  

  public String getMetadataJson ();
  public void setMetadataJson (String metadataJson);
  

  public ContentComponentStatus getStatus ();
  public void setStatus (ContentComponentStatus status);
  

  public Integer getVersion ();
  public void setVersion (Integer version);
  

  public LocalDateTime getCreatedAt ();
  public void setCreatedAt (LocalDateTime createdAt);
  

  public LocalDateTime getUpdatedAt ();
  public void setUpdatedAt (LocalDateTime updatedAt);
  

  public LocalDateTime getPublishedAt ();
  public void setPublishedAt (LocalDateTime publishedAt);
  

  public String getCreatedBy ();
  public void setCreatedBy (String createdBy);
  

  public String getUpdatedBy ();
  public void setUpdatedBy (String updatedBy);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

}
