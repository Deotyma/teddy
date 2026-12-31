package com.teddy_blue.dtos;

import com.teddy_blue.Entities.Skill;

public record SkillItem(Long id, String label) {

    public static SkillItem of(Skill skill) {
	return new SkillItem(skill.getId(), skill.getLabel());
    }
}
