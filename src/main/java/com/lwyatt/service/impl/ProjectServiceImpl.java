package com.lwyatt.service.impl;

import com.lwyatt.pojo.Project;
import com.lwyatt.repository.mapper.ProjectMapper;
import com.lwyatt.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectMapper projectMapper) {
        this.projectMapper = projectMapper;
    }

    @Override
    public List<Project> listProjects() {
        return projectMapper.listAll();
    }

    @Override
    public Project getById(Long id) {
        if (id == null) {
            return null;
        }
        return projectMapper.findById(id);
    }

    @Override
    public void createProject(Project project) {
        if (project == null) {
            return;
        }
        projectMapper.insert(project);
    }

    @Override
    public void updateProject(Project project) {
        if (project == null || project.getId() == null) {
            return;
        }
        projectMapper.update(project);
    }

    @Override
    public void deleteProject(Long id) {
        if (id == null) {
            return;
        }
        projectMapper.deleteById(id);
    }
}
