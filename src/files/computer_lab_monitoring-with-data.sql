/*
 Navicat Premium Data Transfer

 Source Server         : localhost - MYSQL 8.34
 Source Server Type    : MySQL
 Source Server Version : 80034 (8.0.34)
 Source Host           : localhost:3307
 Source Schema         : computer_lab_monitoring

 Target Server Type    : MySQL
 Target Server Version : 80034 (8.0.34)
 File Encoding         : 65001

 Date: 27/11/2024 20:48:44
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for computer_software
-- ----------------------------
DROP TABLE IF EXISTS `computer_software`;
CREATE TABLE `computer_software`  (
  `computer_id` int NOT NULL,
  `software_id` int NOT NULL,
  `installation_date` date NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`computer_id`, `software_id`) USING BTREE,
  INDEX `software_id`(`software_id` ASC) USING BTREE,
  CONSTRAINT `computer_software_ibfk_1` FOREIGN KEY (`computer_id`) REFERENCES `computers` (`computer_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `computer_software_ibfk_2` FOREIGN KEY (`software_id`) REFERENCES `software_inventory` (`software_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of computer_software
-- ----------------------------

-- ----------------------------
-- Table structure for computers
-- ----------------------------
DROP TABLE IF EXISTS `computers`;
CREATE TABLE `computers`  (
  `computer_id` int NOT NULL AUTO_INCREMENT,
  `lab_id` int NULL DEFAULT NULL,
  `hostname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `ip_address` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `mac_address` varchar(17) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `specifications` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `status` enum('Working','Under Maintenance','Out of Order') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'Working',
  `purchase_date` date NULL DEFAULT NULL,
  `warranty_expiry` date NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`computer_id`) USING BTREE,
  INDEX `lab_id`(`lab_id` ASC) USING BTREE,
  INDEX `idx_computer_status`(`status` ASC) USING BTREE,
  CONSTRAINT `computers_ibfk_1` FOREIGN KEY (`lab_id`) REFERENCES `laboratories` (`lab_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of computers
-- ----------------------------
INSERT INTO `computers` VALUES (1, 1, 'PC-MAIN-01', '192.168.1.101', '00:1A:2B:3C:4D:5E', 'Intel i7, 16GB RAM, 512GB SSD', 'Working', '2023-01-15', '2026-01-15', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `computers` VALUES (2, 1, 'PC-MAIN-02', '192.168.1.102', '00:1A:2B:3C:4D:5F', 'Intel i7, 16GB RAM, 512GB SSD', 'Working', '2023-01-15', '2026-01-15', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `computers` VALUES (3, 2, 'PC-ADV-01', '192.168.1.201', '00:1A:2B:3C:4D:6E', 'Intel i9, 32GB RAM, 1TB SSD', 'Working', '2023-02-20', '2026-02-20', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `computers` VALUES (4, 2, 'PC-ADV-02', '192.168.1.202', '00:1A:2B:3C:4D:6F', 'Intel i9, 32GB RAM, 1TB SSD', 'Under Maintenance', '2023-02-20', '2026-02-20', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `computers` VALUES (5, 3, 'PC-PROG-01', '192.168.1.301', '00:1A:2B:3C:4D:7E', 'Intel i5, 8GB RAM, 256GB SSD', 'Working', '2023-03-10', '2026-03-10', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `computers` VALUES (6, 4, 'PC-NET-01', '192.168.1.401', '00:1A:2B:3C:4D:8E', 'Intel i7, 16GB RAM, 512GB SSD', 'Out of Order', '2023-04-05', '2026-04-05', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `computers` VALUES (7, 1, 'PC-A1', '192.168.1.101', '00:1A:2B:3C:4D:5E', 'Intel i7, 16GB RAM', 'Working', '2023-01-15', '2026-01-15', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `computers` VALUES (8, 1, 'PC-A2', '192.168.1.102', '00:1A:2B:3C:4D:5F', 'Intel i7, 16GB RAM', 'Working', '2023-01-15', '2026-01-15', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `computers` VALUES (9, 2, 'PC-B1', '192.168.1.201', '00:1A:2B:3C:4E:5E', 'Intel i9, 32GB RAM', 'Working', '2023-02-20', '2026-02-20', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `computers` VALUES (10, 2, 'PC-B2', '192.168.1.202', '00:1A:2B:3C:4E:5F', 'Intel i9, 32GB RAM', 'Working', '2023-02-20', '2026-02-20', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `computers` VALUES (11, 3, 'PC-C1', '192.168.1.301', '00:1A:2B:3C:4F:5E', 'Intel i5, 8GB RAM', 'Working', '2023-03-10', '2026-03-10', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `computers` VALUES (12, 3, 'PC-C2', '192.168.1.302', '00:1A:2B:3C:4F:5F', 'Intel i5, 8GB RAM', 'Working', '2023-03-10', '2026-03-10', '2024-11-26 22:13:25', '2024-11-26 22:13:25');

-- ----------------------------
-- Table structure for issues
-- ----------------------------
DROP TABLE IF EXISTS `issues`;
CREATE TABLE `issues`  (
  `issue_id` int NOT NULL AUTO_INCREMENT,
  `computer_id` int NULL DEFAULT NULL,
  `reported_by` int NULL DEFAULT NULL,
  `assigned_to` int NULL DEFAULT NULL,
  `issue_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `priority` enum('Low','Medium','High') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'Medium',
  `status` enum('Open','In Progress','Resolved','Closed') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'Open',
  `reported_date` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `resolved_date` datetime NULL DEFAULT NULL,
  `resolution_notes` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`issue_id`) USING BTREE,
  INDEX `computer_id`(`computer_id` ASC) USING BTREE,
  INDEX `reported_by`(`reported_by` ASC) USING BTREE,
  INDEX `assigned_to`(`assigned_to` ASC) USING BTREE,
  INDEX `idx_issues_status`(`status` ASC) USING BTREE,
  CONSTRAINT `issues_ibfk_1` FOREIGN KEY (`computer_id`) REFERENCES `computers` (`computer_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `issues_ibfk_2` FOREIGN KEY (`reported_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `issues_ibfk_3` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of issues
-- ----------------------------
INSERT INTO `issues` VALUES (1, 4, 4, 2, 'Hardware', 'Computer not turning on', 'High', 'Resolved', '2024-01-12 09:15:00', '2024-01-12 11:30:00', 'Replaced faulty power supply', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `issues` VALUES (2, 6, 6, 5, 'Hardware', 'No display output', 'High', 'In Progress', '2024-01-13 14:20:00', NULL, NULL, '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `issues` VALUES (3, 2, 3, 2, 'Software', 'Microsoft Office not responding', 'Medium', 'Resolved', '2024-01-14 10:30:00', '2024-01-14 11:45:00', 'Repaired Office installation', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `issues` VALUES (4, 5, 4, 5, 'Software', 'Slow system performance', 'Low', 'Open', '2024-01-15 13:45:00', NULL, NULL, '2024-11-26 18:39:04', '2024-11-26 18:39:04');

-- ----------------------------
-- Table structure for laboratories
-- ----------------------------
DROP TABLE IF EXISTS `laboratories`;
CREATE TABLE `laboratories`  (
  `lab_id` int NOT NULL AUTO_INCREMENT,
  `lab_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `capacity` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`lab_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of laboratories
-- ----------------------------
INSERT INTO `laboratories` VALUES (1, 'Main Computer Lab', 'Ground Floor, Building A', 30, '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `laboratories` VALUES (2, 'Advanced Computing Lab', 'First Floor, Building B', 25, '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `laboratories` VALUES (3, 'Programming Lab', 'Second Floor, Building A', 20, '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `laboratories` VALUES (4, 'Networking Lab', 'Ground Floor, Building C', 15, '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `laboratories` VALUES (5, 'Main Lab A', 'Ground Floor, Building A', 30, '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `laboratories` VALUES (6, 'Programming Lab B', 'First Floor, Building B', 25, '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `laboratories` VALUES (7, 'Networking Lab C', 'Second Floor, Building A', 20, '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `laboratories` VALUES (8, 'Advanced Lab D', 'Ground Floor, Building C', 15, '2024-11-26 22:13:25', '2024-11-26 22:13:25');

-- ----------------------------
-- Table structure for maintenance_records
-- ----------------------------
DROP TABLE IF EXISTS `maintenance_records`;
CREATE TABLE `maintenance_records`  (
  `record_id` int NOT NULL AUTO_INCREMENT,
  `computer_id` int NULL DEFAULT NULL,
  `technician_id` int NULL DEFAULT NULL,
  `maintenance_type` enum('Preventive','Corrective') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `maintenance_date` date NOT NULL,
  `cost` decimal(10, 2) NULL DEFAULT NULL,
  `status` enum('Pending','In Progress','Completed') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'Pending',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`record_id`) USING BTREE,
  INDEX `computer_id`(`computer_id` ASC) USING BTREE,
  INDEX `technician_id`(`technician_id` ASC) USING BTREE,
  INDEX `idx_maintenance_date`(`maintenance_date` ASC) USING BTREE,
  CONSTRAINT `maintenance_records_ibfk_1` FOREIGN KEY (`computer_id`) REFERENCES `computers` (`computer_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `maintenance_records_ibfk_2` FOREIGN KEY (`technician_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of maintenance_records
-- ----------------------------
INSERT INTO `maintenance_records` VALUES (5, 1, 2, 'Preventive', 'Regular cleaning and updates', '2024-11-25', 50.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (6, 2, 5, 'Corrective', 'Replace faulty RAM', '2024-11-24', 120.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (7, 3, 2, 'Preventive', 'Software updates', '2024-11-23', 30.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (8, 4, 5, 'Corrective', 'Fix power supply', '2024-11-18', 150.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (9, 5, 2, 'Preventive', 'System optimization', '2024-11-17', 30.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (10, 1, 5, 'Preventive', 'Regular maintenance', '2024-11-16', 50.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (11, 2, 2, 'Preventive', 'Regular cleaning', '2024-11-11', 50.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (12, 3, 5, 'Corrective', 'Replace keyboard', '2024-11-10', 80.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (13, 4, 2, 'Preventive', 'Quarterly maintenance', '2024-11-09', 100.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (14, 5, 5, 'Corrective', 'Monitor repair', '2024-11-04', 200.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (15, 1, 2, 'Preventive', 'Regular updates', '2024-11-03', 50.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (16, 2, 5, 'Preventive', 'System maintenance', '2024-11-02', 50.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (17, 3, 2, 'Corrective', 'Network card replacement', '2024-10-29', 90.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');
INSERT INTO `maintenance_records` VALUES (18, 4, 5, 'Preventive', 'Deep cleaning', '2024-10-28', 80.00, 'Completed', '2024-11-26 22:13:25', '2024-11-26 22:13:25');

-- ----------------------------
-- Table structure for software_inventory
-- ----------------------------
DROP TABLE IF EXISTS `software_inventory`;
CREATE TABLE `software_inventory`  (
  `software_id` int NOT NULL AUTO_INCREMENT,
  `software_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `version` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `license_key` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `license_expiry` date NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`software_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of software_inventory
-- ----------------------------
INSERT INTO `software_inventory` VALUES (1, 'Windows 11 Pro', '22H2', 'XXXXX-XXXXX-XXXXX-XXXXX-XXXXX', '2026-12-31', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `software_inventory` VALUES (2, 'Microsoft Office', '2021', 'XXXXX-XXXXX-XXXXX-XXXXX-XXXXX', '2025-12-31', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `software_inventory` VALUES (3, 'Adobe Creative Suite', '2024', 'XXXXX-XXXXX-XXXXX-XXXXX-XXXXX', '2025-06-30', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `software_inventory` VALUES (4, 'Visual Studio', '2022', 'XXXXX-XXXXX-XXXXX-XXXXX-XXXXX', '2025-12-31', '2024-11-26 18:39:04', '2024-11-26 18:39:04');
INSERT INTO `software_inventory` VALUES (5, 'MATLAB', 'R2024a', 'XXXXX-XXXXX-XXXXX-XXXXX-XXXXX', '2025-12-31', '2024-11-26 18:39:04', '2024-11-26 18:39:04');

-- ----------------------------
-- Table structure for usage_logs
-- ----------------------------
DROP TABLE IF EXISTS `usage_logs`;
CREATE TABLE `usage_logs`  (
  `log_id` int NOT NULL AUTO_INCREMENT,
  `computer_id` int NULL DEFAULT NULL,
  `user_id` int NULL DEFAULT NULL,
  `login_time` datetime NOT NULL,
  `logout_time` datetime NULL DEFAULT NULL,
  `purpose` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`log_id`) USING BTREE,
  INDEX `computer_id`(`computer_id` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_usage_logs_date`(`login_time` ASC) USING BTREE,
  CONSTRAINT `usage_logs_ibfk_1` FOREIGN KEY (`computer_id`) REFERENCES `computers` (`computer_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `usage_logs_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of usage_logs
-- ----------------------------
INSERT INTO `usage_logs` VALUES (6, 1, 4, '2024-11-26 19:13:25', '2024-11-26 22:13:25', 'Programming Class', '2024-11-26 22:13:25');
INSERT INTO `usage_logs` VALUES (7, 2, 6, '2024-11-25 22:13:25', '2024-11-26 02:13:25', 'Self-Study', '2024-11-26 22:13:25');
INSERT INTO `usage_logs` VALUES (8, 1, 4, '2024-11-25 22:13:25', '2024-11-26 04:13:25', 'Project Work', '2024-11-26 22:13:25');
INSERT INTO `usage_logs` VALUES (9, 3, 6, '2024-11-24 22:13:25', '2024-11-25 02:13:25', 'Assignment', '2024-11-26 22:13:25');
INSERT INTO `usage_logs` VALUES (10, 4, 4, '2024-11-24 22:13:25', '2024-11-25 06:13:25', 'Programming Practice', '2024-11-26 22:13:25');
INSERT INTO `usage_logs` VALUES (11, 2, 6, '2024-11-23 22:13:25', '2024-11-24 02:13:25', 'Database Workshop', '2024-11-26 22:13:25');
INSERT INTO `usage_logs` VALUES (12, 1, 4, '2024-11-22 22:13:25', '2024-11-23 02:13:25', 'Web Development', '2024-11-26 22:13:25');
INSERT INTO `usage_logs` VALUES (13, 3, 6, '2024-11-21 22:13:25', '2024-11-22 02:13:25', 'Network Configuration', '2024-11-26 22:13:25');
INSERT INTO `usage_logs` VALUES (14, 4, 4, '2024-11-20 22:13:25', '2024-11-21 02:13:25', 'Cisco Training', '2024-11-26 22:13:25');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `full_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `role` enum('Admin','Lab Technician','Instructor','Student') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `contact_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `email`(`email` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, 'admin1', 'admin1', 'Admin', 'Admin', 'adminn@email.com', '+639778066348', '2024-11-26 18:39:04', '2024-11-26 20:23:46');
INSERT INTO `users` VALUES (2, 'tech1', 'tech1', 'Technician1', 'Lab Technician', 'tech1@email.com', '+639778065341', '2024-11-26 18:39:04', '2024-11-27 20:17:51');
INSERT INTO `users` VALUES (3, 'inst1', 'inst1', 'Instructor1', 'Instructor', 'inst1n@email.com', '+639778062341', '2024-11-26 18:39:04', '2024-11-27 20:17:53');
INSERT INTO `users` VALUES (4, 'stud1', 'stud1', 'Student1', 'Student', 'stud1@email.com', '+639778966341', '2024-11-26 18:39:04', '2024-11-27 20:17:55');
INSERT INTO `users` VALUES (5, 'tech2', 'tech2', 'Technician2', 'Lab Technician', 'tech2n@email.com', '+639778026341', '2024-11-26 18:39:04', '2024-11-27 20:17:57');
INSERT INTO `users` VALUES (6, 'stud2', 'stud2', 'Student2', 'Student', 'stud2@email.com', '+639778096341', '2024-11-26 18:39:04', '2024-11-27 20:17:59');

SET FOREIGN_KEY_CHECKS = 1;
