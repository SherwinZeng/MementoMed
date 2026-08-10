CREATE DATABASE IF NOT EXISTS `memento_medical_education`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

GRANT ALL PRIVILEGES ON `memento_medical_education`.*
    TO 'memento_med'@'%';

FLUSH PRIVILEGES;
