package com.github.hwc2243.cms.model.base;

import com.github.hwc2243.cms.model.ContentComponent;
import com.github.hwc2243.cms.model.Page;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentContentState;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BasePageComponent<PAGE, CONTENTCOMPONENT>
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public Integer getSortOrder ();
  public void setSortOrder (Integer sortOrder);
  

  public PageComponentBlockType getBlockType ();
  public void setBlockType (PageComponentBlockType blockType);
  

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
  

  public Boolean getVisible ();
  public void setVisible (Boolean visible);
  

  public PageComponentContentState getContentState ();
  public void setContentState (PageComponentContentState contentState);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

  public PAGE getPage ();
  public void setPage (PAGE page);
  

  public CONTENTCOMPONENT getContentComponent ();
  public void setContentComponent (CONTENTCOMPONENT contentComponent);
  

}
