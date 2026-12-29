package com.github.hwc2243.cms.entity;


import com.github.hwc2243.cms.entity.base.BasePageEntity;
import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.model.Page;
import com.github.hwc2243.cms.model.PageStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="Page")
@Table(name="page",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = {
                       "parentPage_id", 
                       "slug"
               })
       }
)
public class PageEntity
    extends BasePageEntity
    implements Page<PageEntity>, Serializable
{
	public PageEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private PageEntity (Builder builder)
    {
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
    }

    public static class Builder {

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

        /**
         * The build method creates and returns the immutable Entity object.
         */
        public PageEntity build() {
            return new PageEntity(this);
        }
    }
}
