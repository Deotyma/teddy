package com.teddy_blue.dtos;

import java.util.Set;

import org.springframework.http.MediaType;
import org.jspecify.annotations.Nullable;
import org.springframework.web.multipart.MultipartFile;

import com.teddy_blue.dtos.validators.FileSize;
import com.teddy_blue.dtos.validators.MimeType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class AnnonceUpdate {
    
    private String id;
        
    	@Nullable
        @Size(max = 255)
        private String title;

        @Nullable
        @Size(max = 5000)
        private String textAnnonce;

        @MimeType({ MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_JPEG_VALUE,
	    MediaType.IMAGE_PNG_VALUE })
        @FileSize
        private MultipartFile photoLink;

        @NotNull
        private String zipCode;
        
        @NotNull
        private String cityCode;
       
        
        @Nullable
        @Positive
        private Long sharingMethodId;

        @Nullable
        @Positive
        private Long categoryId;

        @NotNull
        @Size(min = 1, max = 3, message = "Choisissez entre 1 et 3 competences")
        private Set<@NotNull @Positive Long> skillIds;

        public AnnonceUpdate() {
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getTextAnnonce() {
            return textAnnonce;
        }

        public void setTextAnnonce(String textAnnonce) {
            this.textAnnonce = textAnnonce;
        }

        public MultipartFile getPhotoLink() {
            return photoLink;
        }

        public void setPhotoLink(MultipartFile photoLink) {
            this.photoLink = photoLink;
        }

        public Long getSharingMethodId() {
            return sharingMethodId;
        }

        public void setSharingMethodId(Long sharingMethodId) {
            this.sharingMethodId = sharingMethodId;
        }

        public Long getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(Long categoryId) {
            this.categoryId = categoryId;
        }

	public String getId() {
	    return id;
	}

	public void setId(String id) {
	    this.id = id;
	}

        public Set<Long> getSkillIds() {
            return skillIds;
        }

        public void setSkillIds(Set<Long> skillIds) {
            this.skillIds = skillIds;
        }

	public String getZipCode() {
	    return zipCode;
	}

	public void setZipCode(String zipCode) {
	    this.zipCode = zipCode;
	}

	public String getCityCode() {
	    return cityCode;
	}

	public void setCityCode(String cityCode) {
	    this.cityCode = cityCode;
	}

}
