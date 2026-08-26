-- Create database
CREATE DATABASE IF NOT EXISTS homework_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE homework_db;

-- Create department table
CREATE TABLE IF NOT EXISTS `department` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(50) NOT NULL UNIQUE,
  `name` VARCHAR(100) NOT NULL,
  `description` VARCHAR(200),
  `create_time` DATETIME,
  `update_time` DATETIME,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create major table
CREATE TABLE IF NOT EXISTS `major` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(50) NOT NULL UNIQUE,
  `name` VARCHAR(100) NOT NULL,
  `department_id` BIGINT NOT NULL,
  `description` VARCHAR(200),
  `create_time` DATETIME,
  `update_time` DATETIME,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create class table
CREATE TABLE IF NOT EXISTS `class` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(50) NOT NULL UNIQUE,
  `name` VARCHAR(100) NOT NULL,
  `grade` VARCHAR(20) NOT NULL,
  `major_id` BIGINT NOT NULL,
  `description` VARCHAR(200),
  `create_time` DATETIME,
  `update_time` DATETIME,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create user table
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `role` VARCHAR(20) NOT NULL,
  `class_id` BIGINT NOT NULL,
  `name` VARCHAR(50),
  `create_time` DATETIME,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create assignment table
CREATE TABLE IF NOT EXISTS `assignment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL,
  `description` TEXT,
  `allowed_types` VARCHAR(200),
  `max_file_size_mb` INT,
  `max_submit_times` INT,
  `publish_time` DATETIME,
  `update_time` DATETIME,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create submission table
CREATE TABLE IF NOT EXISTS `submission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `assignment_id` BIGINT NOT NULL,
  `student_id` BIGINT NOT NULL,
  `submit_count` INT NOT NULL,
  `file_original_name` VARCHAR(255),
  `file_storage_name` VARCHAR(255),
  `file_size` BIGINT,
  `file_ext` VARCHAR(20),
  `submit_time` DATETIME,
  PRIMARY KEY (`id`),
  INDEX `idx_student_assignment` (`student_id`, `assignment_id`),
  INDEX `idx_assignment` (`assignment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create grade dimension table
CREATE TABLE IF NOT EXISTS `grade_dimension` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `assignment_id` BIGINT NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `description` VARCHAR(500),
  `weight` DECIMAL(5,2) NOT NULL DEFAULT 1.00,
  `max_score` DECIMAL(10,2) NOT NULL DEFAULT 100.00,
  `create_time` DATETIME,
  `update_time` DATETIME,
  PRIMARY KEY (`id`),
  INDEX `idx_assignment` (`assignment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create grade table
CREATE TABLE IF NOT EXISTS `grade` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `submission_id` BIGINT NOT NULL,
  `assignment_id` BIGINT NOT NULL,
  `student_id` BIGINT NOT NULL,
  `grader_id` BIGINT NOT NULL,
  `dimension_id` BIGINT,
  `score` DECIMAL(10,2) NOT NULL,
  `grade_type` VARCHAR(20) NOT NULL DEFAULT 'PERCENTAGE',
  `grade_level` VARCHAR(10),
  `comment` TEXT,
  `create_time` DATETIME,
  `update_time` DATETIME,
  PRIMARY KEY (`id`),
  INDEX `idx_submission` (`submission_id`),
  INDEX `idx_assignment` (`assignment_id`),
  INDEX `idx_student` (`student_id`),
  INDEX `idx_dimension` (`dimension_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create comment template table
CREATE TABLE IF NOT EXISTS `comment_template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `assignment_id` BIGINT,
  `dimension_id` BIGINT,
  `title` VARCHAR(200) NOT NULL,
  `content` TEXT NOT NULL,
  `score_min` DECIMAL(10,2),
  `score_max` DECIMAL(10,2),
  `create_time` DATETIME,
  `update_time` DATETIME,
  PRIMARY KEY (`id`),
  INDEX `idx_assignment` (`assignment_id`),
  INDEX `idx_dimension` (`dimension_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create grade history table for audit
CREATE TABLE IF NOT EXISTS `grade_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `grade_id` BIGINT NOT NULL,
  `old_score` DECIMAL(10,2),
  `new_score` DECIMAL(10,2),
  `old_comment` TEXT,
  `new_comment` TEXT,
  `modified_by` BIGINT NOT NULL,
  `create_time` DATETIME,
  PRIMARY KEY (`id`),
  INDEX `idx_grade` (`grade_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Update submission table for preview conversion
ALTER TABLE `submission` ADD COLUMN IF NOT EXISTS `converted_pdf_name` VARCHAR(255);
ALTER TABLE `submission` ADD COLUMN IF NOT EXISTS `convert_status` VARCHAR(50);

-- Create preview history table
CREATE TABLE IF NOT EXISTS `preview_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `submission_id` BIGINT NOT NULL,
  `file_name` VARCHAR(255),
  `preview_time` DATETIME,
  `duration_seconds` INT,
  `page_count` INT,
  `last_page` INT,
  PRIMARY KEY (`id`),
  INDEX `idx_user` (`user_id`),
  INDEX `idx_submission` (`submission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create annotation table
CREATE TABLE IF NOT EXISTS `annotation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `submission_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `page_number` INT NOT NULL,
  `annotation_type` VARCHAR(50),
  `color` VARCHAR(20),
  `stroke_width` FLOAT,
  `opacity` FLOAT,
  `points` TEXT,
  `text_content` TEXT,
  `x_position` FLOAT,
  `y_position` FLOAT,
  `width` FLOAT,
  `height` FLOAT,
  `create_time` DATETIME,
  `update_time` DATETIME,
  PRIMARY KEY (`id`),
  INDEX `idx_submission` (`submission_id`),
  INDEX `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create notification table
CREATE TABLE IF NOT EXISTS `notification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `type` VARCHAR(50) NOT NULL,
  `title` VARCHAR(200) NOT NULL,
  `content` TEXT,
  `related_id` BIGINT,
  `related_type` VARCHAR(50),
  `is_read` TINYINT(1) NOT NULL DEFAULT 0,
  `create_time` DATETIME,
  PRIMARY KEY (`id`),
  INDEX `idx_user` (`user_id`),
  INDEX `idx_user_read` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create notification preference table
CREATE TABLE IF NOT EXISTS `notification_preference` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL UNIQUE,
  `assignment_publish_in_app` TINYINT(1) NOT NULL DEFAULT 1,
  `assignment_publish_email` TINYINT(1) NOT NULL DEFAULT 0,
  `assignment_publish_browser` TINYINT(1) NOT NULL DEFAULT 1,
  `deadline_reminder_in_app` TINYINT(1) NOT NULL DEFAULT 1,
  `deadline_reminder_email` TINYINT(1) NOT NULL DEFAULT 0,
  `deadline_reminder_browser` TINYINT(1) NOT NULL DEFAULT 1,
  `grade_publish_in_app` TINYINT(1) NOT NULL DEFAULT 1,
  `grade_publish_email` TINYINT(1) NOT NULL DEFAULT 1,
  `grade_publish_browser` TINYINT(1) NOT NULL DEFAULT 1,
  `extension_result_in_app` TINYINT(1) NOT NULL DEFAULT 1,
  `extension_result_email` TINYINT(1) NOT NULL DEFAULT 1,
  `extension_result_browser` TINYINT(1) NOT NULL DEFAULT 1,
  `system_announcement_in_app` TINYINT(1) NOT NULL DEFAULT 1,
  `system_announcement_email` TINYINT(1) NOT NULL DEFAULT 1,
  `system_announcement_browser` TINYINT(1) NOT NULL DEFAULT 1,
  `reminder_24h` TINYINT(1) NOT NULL DEFAULT 1,
  `reminder_12h` TINYINT(1) NOT NULL DEFAULT 1,
  `reminder_1h` TINYINT(1) NOT NULL DEFAULT 1,
  `update_time` DATETIME,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Note: User data and assignment data will be initialized by Spring Boot DataInitializer
-- This ensures proper BCrypt password encoding

-- Create plagiarism check table
CREATE TABLE IF NOT EXISTS `plagiarism_check` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `assignment_id` BIGINT NOT NULL,
  `check_type` VARCHAR(50) NOT NULL DEFAULT 'SAME_CLASS',
  `status` VARCHAR(50) NOT NULL DEFAULT 'PENDING',
  `total_submissions` INT DEFAULT 0,
  `checked_count` INT DEFAULT 0,
  `high_risk_count` INT DEFAULT 0,
  `medium_risk_count` INT DEFAULT 0,
  `low_risk_count` INT DEFAULT 0,
  `similarity_threshold` DOUBLE DEFAULT 0.6,
  `start_time` DATETIME,
  `end_time` DATETIME,
  `error_message` TEXT,
  PRIMARY KEY (`id`),
  INDEX `idx_assignment` (`assignment_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create plagiarism result table
CREATE TABLE IF NOT EXISTS `plagiarism_result` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `check_id` BIGINT NOT NULL,
  `submission_id` BIGINT NOT NULL,
  `student_id` BIGINT NOT NULL,
  `compared_submission_id` BIGINT,
  `compared_student_id` BIGINT,
  `similarity_score` DOUBLE NOT NULL,
  `risk_level` VARCHAR(50),
  `similar_segments` TEXT,
  `extracted_text` TEXT,
  `compared_extracted_text` TEXT,
  `check_time` DATETIME,
  `is_historical` TINYINT(1) DEFAULT 0,
  `source_type` VARCHAR(50),
  PRIMARY KEY (`id`),
  INDEX `idx_check` (`check_id`),
  INDEX `idx_submission` (`submission_id`),
  INDEX `idx_student` (`student_id`),
  INDEX `idx_risk_level` (`risk_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create operation log table for audit
CREATE TABLE IF NOT EXISTS `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型：LOGIN, LOGOUT, CREATE, UPDATE, DELETE, SUBMIT, GRADE, DOWNLOAD',
  `operation_module` VARCHAR(100) NOT NULL COMMENT '操作模块：USER, ASSIGNMENT, SUBMISSION, GRADE, NOTIFICATION, PLAGIARISM',
  `operation_desc` VARCHAR(500) COMMENT '操作描述',
  `user_id` BIGINT NOT NULL COMMENT '操作人ID',
  `username` VARCHAR(50) COMMENT '操作人用户名',
  `user_name` VARCHAR(50) COMMENT '操作人姓名',
  `target_id` BIGINT COMMENT '操作对象ID',
  `target_type` VARCHAR(100) COMMENT '操作对象类型',
  `target_name` VARCHAR(200) COMMENT '操作对象名称',
  `before_data` TEXT COMMENT '操作前数据(JSON)',
  `after_data` TEXT COMMENT '操作后数据(JSON)',
  `ip_address` VARCHAR(50) COMMENT 'IP地址',
  `user_agent` VARCHAR(500) COMMENT '用户代理',
  `request_url` VARCHAR(500) COMMENT '请求URL',
  `request_method` VARCHAR(20) COMMENT '请求方法',
  `execution_time` BIGINT COMMENT '执行耗时(ms)',
  `is_success` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否成功',
  `error_message` TEXT COMMENT '错误信息',
  `is_abnormal` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否异常操作',
  `abnormal_type` VARCHAR(50) COMMENT '异常类型：FREQUENT, NON_WORKING_HOURS, LARGE_DOWNLOAD',
  `is_processed` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已处理',
  `processed_by` BIGINT COMMENT '处理人ID',
  `processed_time` DATETIME COMMENT '处理时间',
  `process_note` VARCHAR(500) COMMENT '处理备注',
  `create_time` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_operation_type` (`operation_type`),
  INDEX `idx_operation_module` (`operation_module`),
  INDEX `idx_create_time` (`create_time`),
  INDEX `idx_is_abnormal` (`is_abnormal`),
  INDEX `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

