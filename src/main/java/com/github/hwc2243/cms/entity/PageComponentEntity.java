package com.github.hwc2243.cms.entity;


import com.github.hwc2243.cms.entity.base.BasePageComponentEntity;
import com.github.hwc2243.cms.entity.ContentComponentEntity;
import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.model.PageComponent;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentContentState;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;

@Entity(name="PageComponent")
@Table(name="pageComponent")
public class PageComponentEntity
    extends BasePageComponentEntity
    implements PageComponent<PageEntity, ContentComponentEntity>, Serializable
{
	public PageComponentEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private PageComponentEntity (Builder builder)
    {
        this.sortOrder = builder.sortOrder;
        this.blockType = builder.blockType;
        this.heading = builder.heading;
        this.body = builder.body;
        this.primaryAssetId = builder.primaryAssetId;
        this.secondaryAssetIds = builder.secondaryAssetIds;
        this.metadataJson = builder.metadataJson;
        this.visible = builder.visible;
        this.contentState = builder.contentState;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private Integer sortOrder = null;
        private PageComponentBlockType blockType = null;
        private String heading = null;
        private String body = null;
        private Long primaryAssetId = null;
        private String secondaryAssetIds = null;
        private String metadataJson = null;
        private Boolean visible = null;
        private PageComponentContentState contentState = null;
        private Long organizationId = null;

        public Builder sortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
            return this;
        }

        public Builder blockType(PageComponentBlockType blockType) {
            this.blockType = blockType;
            return this;
        }

        public Builder heading(String heading) {
            this.heading = heading;
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder primaryAssetId(Long primaryAssetId) {
            this.primaryAssetId = primaryAssetId;
            return this;
        }

        public Builder secondaryAssetIds(String secondaryAssetIds) {
            this.secondaryAssetIds = secondaryAssetIds;
            return this;
        }

        public Builder metadataJson(String metadataJson) {
            this.metadataJson = metadataJson;
            return this;
        }

        public Builder visible(Boolean visible) {
            this.visible = visible;
            return this;
        }

        public Builder contentState(PageComponentContentState contentState) {
            this.contentState = contentState;
            return this;
        }

        public Builder organizationId(Long organizationId) {
            this.organizationId = organizationId;
            return this;
        }

        /**
         * The build method creates and returns the immutable Entity object.
         */
        public PageComponentEntity build() {
            return new PageComponentEntity(this);
        }
    }
}
