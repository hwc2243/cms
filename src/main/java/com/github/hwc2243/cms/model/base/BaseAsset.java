package com.github.hwc2243.cms.model.base;

import com.github.hwc2243.cms.model.AssetAssetType;
import com.github.hwc2243.cms.model.AssetStatus;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BaseAsset
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public String getName ();
  public void setName (String name);
  

  public String getDescription ();
  public void setDescription (String description);
  

  public AssetAssetType getAssetType ();
  public void setAssetType (AssetAssetType assetType);
  

  public AssetStatus getStatus ();
  public void setStatus (AssetStatus status);
  

  public Long getDocumentId ();
  public void setDocumentId (Long documentId);
  

  public String getExternalUrl ();
  public void setExternalUrl (String externalUrl);
  

  public String getExternalId ();
  public void setExternalId (String externalId);
  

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
  

}
