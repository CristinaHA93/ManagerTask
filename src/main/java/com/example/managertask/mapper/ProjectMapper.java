package com.example.managertask.mapper;

import com.example.managertask.dto.ProjectRequest;
import com.example.managertask.dto.ProjectResponse;
import com.example.managertask.model.Project;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public Project toEntity(ProjectRequest projectRequest) {
        Project project = new Project();
        project.setName(projectRequest.name());
        project.setDescription(projectRequest.description());
        return project;
    }

    public ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getCreatedBy().getId(),
                project.getCreatedBy().getName(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    public void updateEntity(ProjectRequest projectRequest, Project project) {
        project.setName(projectRequest.name());
        project.setDescription(projectRequest.description());
    }

    public void patchEntity(ProjectRequest projectRequest, Project project) {
        if (projectRequest.name() != null) {
            project.setName(projectRequest.name());
        }
        if (projectRequest.description() != null) {
            project.setDescription(projectRequest.description());
        }
    }
}
