package com.lwyatt.controller.blog;

import com.lwyatt.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }
//它带着项目列表就来了
    @GetMapping("/projects")
    public String projects(Model model) {
        model.addAttribute("projects", projectService.listProjects());
        return "blog/projects";
    }
}
