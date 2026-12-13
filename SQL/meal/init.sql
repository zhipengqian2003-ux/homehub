-- ============================================================
-- homehub 项目数据库初始化脚本
--
-- 用法（在项目根目录执行）：
--   mysql -u root -p < init.sql
--
-- 说明：
--   - 项目名已从 dinner 改为 homehub；数据库名仍保留 dinner，避免迁移现有数据
--   - 只包含项目实际使用的表，所有语句均可重复执行
--   - 测试库可复制本文件，把 dinner 替换为 dinner_test
--   - 后端：server-java（Spring Boot + MyBatis）
-- ============================================================

CREATE DATABASE IF NOT EXISTS `dinner` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `dinner`;

-- 用户表：登录、注册
CREATE TABLE IF NOT EXISTS `users` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 饭店表：每个用户维护自己的饭店列表
CREATE TABLE IF NOT EXISTS `restaurants` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` INT NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `enabled` TINYINT(1) NOT NULL DEFAULT 1,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT `fk_restaurant_user` FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 菜品表：归属于饭店，抽奖时可选
CREATE TABLE IF NOT EXISTS `dishes` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `restaurant_id` INT NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `price` DECIMAL(10, 2) NOT NULL,
  `enabled` TINYINT(1) NOT NULL DEFAULT 1,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT `fk_dish_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 体重记录表：每个用户每天一条，同一天重复提交时更新体重
CREATE TABLE IF NOT EXISTS `weight_records` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` INT NOT NULL,
  `weight` DECIMAL(5, 2) NOT NULL,
  `record_date` DATE NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_weight_user_date` (`user_id`, `record_date`),
  CONSTRAINT `fk_weight_user` FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
