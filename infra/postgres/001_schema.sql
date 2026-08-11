CREATE TABLE member (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    attribution VARCHAR(80) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE project (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    start_date DATE NOT NULL,
    planned_end_date DATE NOT NULL,
    actual_end_date DATE,
    total_budget NUMERIC(19, 2) NOT NULL CHECK (total_budget >= 0),
    description VARCHAR(4000) NOT NULL,
    manager_id BIGINT NOT NULL REFERENCES member(id),
    status VARCHAR(30) NOT NULL CHECK (status IN (
        'EM_ANALISE', 'ANALISE_REALIZADA', 'ANALISE_APROVADA', 'INICIADO',
        'PLANEJADO', 'EM_ANDAMENTO', 'ENCERRADO', 'CANCELADO'
    )),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT ck_project_dates CHECK (planned_end_date >= start_date),
    CONSTRAINT ck_project_actual_end CHECK (actual_end_date IS NULL OR actual_end_date >= start_date)
);

CREATE TABLE project_member (
    project_id BIGINT NOT NULL REFERENCES project(id) ON DELETE CASCADE,
    member_id BIGINT NOT NULL REFERENCES member(id),
    PRIMARY KEY (project_id, member_id)
);

CREATE INDEX idx_project_status ON project(status);
CREATE INDEX idx_project_name ON project(name);
CREATE INDEX idx_project_manager ON project(manager_id);
CREATE INDEX idx_project_member_member ON project_member(member_id);

