USE `memento_medical_education`;

CREATE TABLE IF NOT EXISTS `edu_medical_term` (
    `id` BIGINT NOT NULL COMMENT 'Medical vocabulary term identifier',
    `english_term` VARCHAR(255) NOT NULL COMMENT 'English medical term',
    `chinese_definition` VARCHAR(512) NOT NULL COMMENT 'Chinese learner-facing definition',
    `pronunciation` VARCHAR(255) NULL COMMENT 'Pronunciation or phonetic transcription',
    `abbreviation` VARCHAR(64) NULL COMMENT 'Common clinical abbreviation',
    `department_code` VARCHAR(64) NOT NULL COMMENT 'Medical department code',
    `difficulty_code` VARCHAR(32) NOT NULL COMMENT 'Medical term difficulty code',
    `clinical_example` VARCHAR(1024) NULL COMMENT 'Clinical usage example',
    `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT 'Whether learners can practice this term',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT 'Logical delete flag',
    `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT 'Creation time',
    `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
        ON UPDATE CURRENT_TIMESTAMP(3) COMMENT 'Last update time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_edu_medical_term_english` (`english_term`, `deleted`),
    KEY `idx_edu_medical_term_department_enabled` (`department_code`, `enabled`, `difficulty_code`),
    KEY `idx_edu_medical_term_abbreviation` (`abbreviation`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = 'Medical English vocabulary terms';
