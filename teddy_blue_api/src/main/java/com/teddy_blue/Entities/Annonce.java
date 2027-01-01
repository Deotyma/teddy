package com.teddy_blue.Entities;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import org.hibernate.annotations.BatchSize;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "t_annonces")
public class Annonce  extends AbstractEntity {
    
    public Annonce() {
	 this.dateAdded = LocalDate.now(); // Sets the current date
    }
    
    @Column(name = "title")
    private String title;
    
    @Column(name = "text_annonce")
    private String textAnnonce;

    @Column(name = "photo_link")
    private String photoLink;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locality_id")
    private Locality locality;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sharing_method_id")
    private SharingMethod sharingMethod;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    // BatchSize : la liste des annonces ne fait pas une requete par annonce
    @ManyToMany
    @JoinTable(name = "t_annonces_skills",
	    joinColumns = @JoinColumn(name = "annonce_id"),
	    inverseJoinColumns = @JoinColumn(name = "skill_id"))
    @BatchSize(size = 50)
    private Set<Skill> skills = new HashSet<>();
    
    @Column(name = "date_added", updatable = false)
    private LocalDate dateAdded;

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

    public String getPhotoLink() {
        return photoLink;
    }

    public void setPhotoLink(String file) {
        this.photoLink = file;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public SharingMethod getSharingMethod() {
        return sharingMethod;
    }

    public void setSharingMethod(SharingMethod sharingMethod) {
        this.sharingMethod = sharingMethod;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Set<Skill> getSkills() {
        return skills;
    }

    public void setSkills(Set<Skill> skills) {
        this.skills = skills;
    }

    public LocalDate getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(LocalDate dateAdded) {
        this.dateAdded = dateAdded;
    }
    
    @PrePersist
    private void dateAdded() {
	setDateAdded(LocalDate.now());
    }

    public Locality getLocality() {
        return locality;
    }

    public void setLocality(Locality locality) {
        this.locality = locality;
    }

    @Override
    public int hashCode() {
	return Objects.hash(textAnnonce, title);
    }

    @Override
    public boolean equals(Object obj) {
	if (this == obj) {// performance
	    return true;
	}
	// pattern matching
	return obj instanceof Annonce other && Objects.equals(textAnnonce,
			other.textAnnonce)
			&& Objects.equals(title, other.title);
    }
    
}
