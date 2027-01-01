package com.teddy_blue.dtos;

import java.util.List;

import com.teddy_blue.Entities.Category;
import com.teddy_blue.Entities.Locality;
import com.teddy_blue.Entities.SharingMethod;

/** Listes de choix de la barre de recherche. */
public record SearchCriteria(List<Locality> localities, List<Category> categories,
	List<SharingMethod> sharingMethods, List<SkillItem> skills) {
}
