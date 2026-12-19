package com.github.hwc2243.cms.entity;


import com.github.hwc2243.cms.entity.base.BaseAssetEntity;
import com.github.hwc2243.cms.model.Asset;
import com.github.hwc2243.cms.model.AssetAssetType;
import com.github.hwc2243.cms.model.AssetStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="Asset")
@Table(name="asset")
public class AssetEntity
    extends BaseAssetEntity
    implements Asset, Serializable
{
	public AssetEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private AssetEntity (Builder builder)
    {
        this.name = builder.name;
        this.description = builder.description;
        this.assetType = builder.assetType;
        this.status = builder.status;
        this.documentId = builder.documentId;
        this.externalUrl = builder.externalUrl;
        this.externalId = builder.externalId;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.createdBy = builder.createdBy;
        this.updatedBy = builder.updatedBy;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private String name = null;
        private String description = null;
        private AssetAssetType assetType = null;
        private AssetStatus status = null;
        private Long documentId = null;
        private String externalUrl = null;
        private String externalId = null;
        private LocalDateTime createdAt = null;
        private LocalDateTime updatedAt = null;
        private String createdBy = null;
        private String updatedBy = null;
        private Long organizationId = null;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder assetType(AssetAssetType assetType) {
            this.assetType = assetType;
            return this;
        }

        public Builder status(AssetStatus status) {
            this.status = status;
            return this;
        }

        public Builder documentId(Long documentId) {
            this.documentId = documentId;
            return this;
        }

        public Builder externalUrl(String externalUrl) {
            this.externalUrl = externalUrl;
            return this;
        }

        public Builder externalId(String externalId) {
            this.externalId = externalId;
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

        /**
         * The build method creates and returns the immutable Entity object.
         */
        public AssetEntity build() {
            return new AssetEntity(this);
        }
    }
}
