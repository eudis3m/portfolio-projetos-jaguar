package br.com.portfolio.dto;

import br.com.portfolio.domain.ProjectStatus;

public class StatusChangeRequest {
    private ProjectStatus status;

    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }
}

