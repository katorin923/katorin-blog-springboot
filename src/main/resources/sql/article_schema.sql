CREATE TABLE IF NOT EXISTS article (
                                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                       title VARCHAR(200) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    content_markdown LONGTEXT NOT NULL,
    category VARCHAR(100) NOT NULL,
    tags_json TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_article_created_at (created_at)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS projects (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        title VARCHAR(200) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    github_link VARCHAR(255) NOT NULL,
    image_path VARCHAR(500) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_projects_created_at (created_at)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
