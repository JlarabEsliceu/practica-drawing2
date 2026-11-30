CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(50)  NOT NULL,
    name     VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    PRIMARY KEY (username)
);

CREATE TABLE IF NOT EXISTS drawings (
    id         INT          NOT NULL AUTO_INCREMENT,
    name       VARCHAR(100) NOT NULL,
    owner      VARCHAR(50)  NOT NULL,
    is_public  BOOLEAN      NOT NULL DEFAULT FALSE,
    trashed    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at DATETIME     NOT NULL,
    updated_at DATETIME     NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (owner) REFERENCES users (username) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS versions (
    id           INT      NOT NULL AUTO_INCREMENT,
    drawing_id   INT      NOT NULL,
    objects      LONGTEXT NOT NULL,
    object_count INT      NOT NULL,
    created_at   DATETIME(3) NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (drawing_id) REFERENCES drawings (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS shares (
    drawing_id INT         NOT NULL,
    username   VARCHAR(50) NOT NULL,
    permission CHAR(1)     NOT NULL,
    PRIMARY KEY (drawing_id, username),
    FOREIGN KEY (drawing_id) REFERENCES drawings (id) ON DELETE CASCADE,
    FOREIGN KEY (username)   REFERENCES users (username) ON DELETE CASCADE,
    CHECK (permission IN ('R', 'W'))
);

INSERT IGNORE INTO users (username, name, password) VALUES ('admin', 'Administrador', 'admin');
