package com.editingplatform.controller;


import com.editingplatform.service.ProjectService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/projects")
@CrossOrigin(origins = "http://localhost:5173")
public class ProjectController {
    private ProjectService projectService;

    public ProjectController(ProjectService projectService) {this.projectService = projectService;}

    @GetMapping


}
