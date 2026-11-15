CREATE TABLE IF NOT EXISTS users (
    id UUID NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('EDITOR', 'CUSTOMER', 'ADMIN'))
);

CREATE TABLE IF NOT EXISTS projects (
    id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    created_by UUID NOT NULL,
    completed_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_projects_created_by FOREIGN KEY (created_by) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS project_members (
    project_id UUID NOT NULL,
    user_id UUID NOT NULL,
    PRIMARY KEY (project_id, user_id),
    CONSTRAINT fk_project_members_project_id FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_members_user_id FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS video (
    id UUID NOT NULL,
    version_no INT NOT NULL,
    project_id UUID NOT NULL,
    uploader_id UUID NOT NULL,
    file_path VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    deleted_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_video_project_id FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_video_uploader_id FOREIGN KEY (uploader_id) REFERENCES users (id),
    CONSTRAINT uq_video_project_version UNIQUE (project_id, version_no)
);

CREATE TABLE IF NOT EXISTS notes (
    id UUID NOT NULL,
    video_id UUID NOT NULL,
    author_id UUID NOT NULL,
    time_stamp BIGINT NOT NULL,
    note_duration FLOAT NOT NULL,
    is_published BOOLEAN NOT NULL,
    status VARCHAR(20) NOT NULL,
    color VARCHAR(20) NOT NULL,
    comment VARCHAR (1000) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_notes_status CHECK (status IN ('ORPHANED', 'ACTIVE')),
    CONSTRAINT fk_notes_video_version_id FOREIGN KEY (video_id) REFERENCES video (id) ON DELETE CASCADE,
    CONSTRAINT fk_notes_author_id FOREIGN KEY (author_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS invite_links (
    id UUID NOT NULL,
    project_id UUID NOT NULL,
    max_uses int NOT NULL,
    current_uses int NOT NULL,
    PRIMARY KEY(id),
    CONSTRAINT fk_invite_links_project_id FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE

);
