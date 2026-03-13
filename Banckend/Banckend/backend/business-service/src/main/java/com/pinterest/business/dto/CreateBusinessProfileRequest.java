package com.pinterest.business.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBusinessProfileRequest {

    @NotBlank(message = "Please provide a valid business name")
    @Size(max = 255, message = "Business name cannot exceed 255 characters")
    private String businessName;

    private String businessType;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    private String websiteUrl;
    private String contactEmail;
    private String contactPhone;
    public String getBusinessName() {
		return businessName;
	}
	public void setBusinessName(String businessName) {
		this.businessName = businessName;
	}
	public String getBusinessType() {
		return businessType;
	}
	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getWebsiteUrl() {
		return websiteUrl;
	}
	public void setWebsiteUrl(String websiteUrl) {
		this.websiteUrl = websiteUrl;
	}
	public String getContactEmail() {
		return contactEmail;
	}
	public void setContactEmail(String contactEmail) {
		this.contactEmail = contactEmail;
	}
	public String getContactPhone() {
		return contactPhone;
	}
	public void setContactPhone(String contactPhone) {
		this.contactPhone = contactPhone;
	}
	public String getLogoUrl() {
		return logoUrl;
	}
	public void setLogoUrl(String logoUrl) {
		this.logoUrl = logoUrl;
	}
	public String getCoverImageUrl() {
		return coverImageUrl;
	}
	public void setCoverImageUrl(String coverImageUrl) {
		this.coverImageUrl = coverImageUrl;
	}
	public List<Long> getShowcaseBoardIds() {
		return showcaseBoardIds;
	}
	public void setShowcaseBoardIds(List<Long> showcaseBoardIds) {
		this.showcaseBoardIds = showcaseBoardIds;
	}
	private String logoUrl;
    private String coverImageUrl;
    private List<Long> showcaseBoardIds;
}
