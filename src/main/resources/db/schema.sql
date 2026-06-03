CREATE TABLE IF NOT EXISTS match_info (
    id BIGINT PRIMARY KEY,
    match_no VARCHAR(64) NOT NULL,
    stage VARCHAR(64) NOT NULL,
    group_name VARCHAR(32),
    home_team_name VARCHAR(64) NOT NULL,
    away_team_name VARCHAR(64) NOT NULL,
    home_score INT,
    away_score INT,
    status INT NOT NULL DEFAULT 0,
    kickoff_time BIGINT NOT NULL,
    stadium VARCHAR(128),
    city VARCHAR(64),
    created_at BIGINT NOT NULL DEFAULT 0,
    updated_at BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS news (
    id BIGINT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    summary VARCHAR(500),
    content TEXT,
    category VARCHAR(64),
    cover_image VARCHAR(255),
    status INT NOT NULL DEFAULT 1,
    is_top INT NOT NULL DEFAULT 0,
    publish_time BIGINT,
    created_at BIGINT NOT NULL DEFAULT 0,
    updated_at BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS group_standing (
    id BIGINT PRIMARY KEY,
    group_name VARCHAR(32) NOT NULL,
    team_id BIGINT,
    team_name VARCHAR(64) NOT NULL,
    played INT NOT NULL DEFAULT 0,
    win_count INT NOT NULL DEFAULT 0,
    draw_count INT NOT NULL DEFAULT 0,
    lose_count INT NOT NULL DEFAULT 0,
    goals_for INT NOT NULL DEFAULT 0,
    goals_against INT NOT NULL DEFAULT 0,
    goal_difference INT NOT NULL DEFAULT 0,
    points INT NOT NULL DEFAULT 0,
    rank_no INT NOT NULL DEFAULT 0,
    created_at BIGINT NOT NULL DEFAULT 0,
    updated_at BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS prediction (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    match_id BIGINT NOT NULL,
    predict_type INT NOT NULL,
    predict_home_score INT,
    predict_away_score INT,
    predict_outcome VARCHAR(16),
    settle_status INT NOT NULL DEFAULT 0,
    reward_points INT NOT NULL DEFAULT 0,
    created_at BIGINT NOT NULL DEFAULT 0,
    updated_at BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY,
    nickname VARCHAR(64) NOT NULL,
    username VARCHAR(64),
    avatar VARCHAR(255),
    phone VARCHAR(32),
    email VARCHAR(128),
    password_hash VARCHAR(64),
    user_type INT NOT NULL DEFAULT 0,
    status INT NOT NULL DEFAULT 1,
    created_at BIGINT NOT NULL DEFAULT 0,
    updated_at BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS point_account (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    total_points INT NOT NULL DEFAULT 0,
    available_points INT NOT NULL DEFAULT 0,
    created_at BIGINT NOT NULL DEFAULT 0,
    updated_at BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS point_log (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    change_type INT NOT NULL,
    change_points INT NOT NULL,
    balance_after INT NOT NULL,
    source_type VARCHAR(32),
    source_id BIGINT,
    remark VARCHAR(255),
    created_at BIGINT NOT NULL DEFAULT 0,
    updated_at BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS admin_operation_log (
    id BIGINT PRIMARY KEY,
    operator_user_id BIGINT NOT NULL,
    operation_type VARCHAR(64) NOT NULL,
    target_type VARCHAR(64) NOT NULL,
    target_id BIGINT,
    content VARCHAR(500) NOT NULL,
    created_at BIGINT NOT NULL DEFAULT 0,
    updated_at BIGINT NOT NULL DEFAULT 0
);
