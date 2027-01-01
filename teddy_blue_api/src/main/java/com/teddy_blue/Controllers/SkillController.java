package com.teddy_blue.Controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.teddy_blue.Services.SkillService;
import com.teddy_blue.dtos.SkillItem;

@RestController
@RequestMapping("/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
	this.skillService = skillService;
    }

    @GetMapping
    public List<SkillItem> getAllSkills() {
	return skillService.findAll();
    }
}
