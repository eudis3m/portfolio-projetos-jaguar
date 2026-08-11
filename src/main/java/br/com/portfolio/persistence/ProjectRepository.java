package br.com.portfolio.persistence;

import br.com.portfolio.domain.Project;
import br.com.portfolio.dto.ProjectFilter;
import java.util.List;

public interface ProjectRepository {
    Project save(Project project);
    Project findById(Long id);
    List<Project> search(ProjectFilter filter);
    List<Project> findAll();
    long countActiveProjectsForMember(Long memberId, Long excludedProjectId);
    void delete(Project project);
}

