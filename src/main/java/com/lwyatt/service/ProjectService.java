package com.lwyatt.service;

import com.lwyatt.pojo.Project;

import java.util.List;

public interface ProjectService {
    List<Project> listProjects();

    Project getById(Long id);

    void createProject(Project project);

    void updateProject(Project project);

    void deleteProject(Long id);
}
