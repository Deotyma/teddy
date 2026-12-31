package com.teddy_blue.Entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Competence que le materiel aide a travailler, par exemple la motricite fine. */
@Entity
@Table(name = "t_skills")
public class Skill extends AbstractEntity {

    @Column(name = "code", updatable = false)
    private String code;

    @Column(name = "label")
    private String label;

    public String getCode() {
	return code;
    }

    public void setCode(String code) {
	this.code = code;
    }

    public String getLabel() {
	return label;
    }

    public void setLabel(String label) {
	this.label = label;
    }
}
