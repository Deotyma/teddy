package com.teddy_blue.Services;

import java.util.List;
import java.util.Set;

import com.teddy_blue.Entities.Skill;
import com.teddy_blue.dtos.SkillItem;

public interface SkillService {

    List<SkillItem> findAll();

    /** Refuse la demande entiere si un seul identifiant n'existe pas. */
    Set<Skill> findAllByIds(Set<Long> ids);
}
