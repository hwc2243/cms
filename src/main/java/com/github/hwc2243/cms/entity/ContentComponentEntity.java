package com.github.hwc2243.cms.entity;


import com.github.hwc2243.cms.entity.base.BaseContentComponentEntity;
import com.github.hwc2243.cms.model.ContentComponent;
import com.github.hwc2243.cms.model.ContentComponentBlockType;
import com.github.hwc2243.cms.model.ContentComponentStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="ContentComponent")
@Table(name="contentComponent",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = {
                       "componentKey"
               })
       }
)
public class ContentComponentEntity
    extends BaseContentComponentEntity
    implements ContentComponent, Serializable
{
	public ContentComponentEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private ContentComponentEntity (Builder builder)
    {
        this.componentKey = builder.componentKey;
        this.title = builder.title;
        this.blockType = builder.blockType;
        this.heading = builder.heading;
        this.body = builder.body;
        this.primaryAssetId = builder.primaryAssetId;
        this.secondaryAssetIds = builder.secondaryAssetIds;
        this.metadataJson = builder.metadataJson;
        this.status = builder.status;
        this.version = builder.version;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.publishedAt = builder.publishedAt;
        this.createdBy = builder.createdBy;
        this.updatedBy = builder.updatedBy;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private String componentKey = null;
        private String title = null;
        private ContentComponentBlockType blockType = null;
        private String heading = null;
        private String body = null;
        private Long primaryAssetId = null;
        private String secondaryAssetIds = null;
        private String metadataJson = null;
        private ContentComponentStatus status = null;
        private Integer version = null;
        private LocalDateTime createdAt = null;
        private LocalDateTime updatedAt = null;
        private LocalDateTime publishedAt = null;
        private String createdBy = null;
        private String updatedBy = null;
        private Long organizationId = null;

        public Builder componentKey(String componentKey) {
            this.componentKey = componentKey;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder blockType(ContentComponentBlockType blockType) {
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

        public Builder status(ContentComponentStatus status) {
            this.status = status;
            return this;
        }

        public Builder version(Integer version) {
            this.version = version;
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

        public Builder publishedAt(LocalDateTime publishedAt) {
            this.publishedAt = publishedAt;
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

        /**
         * The build method creates and returns the immutable Entity object.
         */
        public ContentComponentEntity build() {
            return new ContentComponentEntity(this);
        }
    }
}
