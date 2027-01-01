package com.teddy_blue.Services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.teddy_blue.Entities.Skill;
import com.teddy_blue.Repositories.SkillRepository;
import com.teddy_blue.dtos.SkillItem;

@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
	this.skillRepository = skillRepository;
    }

    @Override
    public List<SkillItem> findAll() {
	return skillRepository.findAll(Sort.by("id")).stream().map(SkillItem::of).toList();
    }

    @Override
    public Set<Skill> findAllByIds(Set<Long> ids) {
	Set<Skill> skills = new HashSet<>(skillRepository.findAllById(ids));
	if (skills.size() != ids.size()) {
	    throw new UnknownSkillException();
	}
	return skills;
    }
}
