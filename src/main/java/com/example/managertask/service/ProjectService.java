package com.example.managertask.service;

import com.example.managertask.exception.InvalidArgumentException;
import com.example.managertask.exception.ProjectNotFoundException;
import com.example.managertask.model.Project;
import com.example.managertask.model.User;
import com.example.managertask.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.example.managertask.dto.ProjectRequest;
import com.example.managertask.dto.ProjectResponse;
import com.example.managertask.mapper.ProjectMapper;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final UserService userService;

    public ProjectResponse createProject(ProjectRequest projectRequest) {
        if (projectRequest.name() == null || projectRequest.name().trim().isEmpty()) {
            throw new InvalidArgumentException("Project name is required");
        }
        User creator = userService.getUserEntityById(projectRequest.createdById());
        Project project = projectMapper.toEntity(projectRequest);
        project.setCreatedBy(creator);
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        Project savedProject = projectRepository.save(project);
        return projectMapper.toResponse(savedProject);
    }

    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(projectMapper::toResponse)
                .collect(Collectors.toList());
    }

    public Optional<ProjectResponse> getProjectById(Long id) {
        return projectRepository.findById(id)
                .map(projectMapper::toResponse);
    }

    public ProjectResponse updateProject(Long id, ProjectRequest projectRequest) {
        if (projectRequest.name() == null || projectRequest.name().trim().isEmpty()) {
            throw new InvalidArgumentException("Project name is required");
        }
        Project projectToUpdate = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        projectMapper.updateEntity(projectRequest, projectToUpdate);
        projectToUpdate.setUpdatedAt(LocalDateTime.now());
        Project savedProject = projectRepository.save(projectToUpdate);
        return projectMapper.toResponse(savedProject);
    }

    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ProjectNotFoundException(id);
        }
        projectRepository.deleteById(id);
    }

    public ProjectResponse patchProject(Long id, ProjectRequest projectRequest) {
        Project projectToUpdate = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        projectMapper.patchEntity(projectRequest, projectToUpdate);
        projectToUpdate.setUpdatedAt(LocalDateTime.now());
        Project savedProject = projectRepository.save(projectToUpdate);
        return projectMapper.toResponse(savedProject);
    }

    public Project getProjectEntityById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }
}
