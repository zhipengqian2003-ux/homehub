-- One-time data-preserving migration for the production dinner schema.
-- Back up the MySQL volume before running. Current production FK names are the
-- InnoDB-generated dishes_ibfk_1 / restaurants_ibfk_1. This moves meal tables;
-- it does not drop dinner or copy meal credentials into video.
CREATE DATABASE IF NOT EXISTS `homehub` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

ALTER TABLE `dinner`.`dishes` DROP FOREIGN KEY `dishes_ibfk_1`;
ALTER TABLE `dinner`.`restaurants` DROP FOREIGN KEY `restaurants_ibfk_1`;

RENAME TABLE
  `dinner`.`users` TO `homehub`.`meal_users`,
  `dinner`.`restaurants` TO `homehub`.`meal_restaurants`,
  `dinner`.`dishes` TO `homehub`.`meal_dishes`;

ALTER TABLE `homehub`.`meal_restaurants`
  ADD CONSTRAINT `fk_meal_restaurant_user` FOREIGN KEY (`user_id`) REFERENCES `meal_users`(`id`) ON DELETE CASCADE;
ALTER TABLE `homehub`.`meal_dishes`
  ADD CONSTRAINT `fk_meal_dish_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `meal_restaurants`(`id`) ON DELETE CASCADE;

CREATE TABLE `homehub`.`meal_weight_records` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` INT NOT NULL,
  `weight` DECIMAL(5, 2) NOT NULL,
  `record_date` DATE NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_meal_weight_user_date` (`user_id`, `record_date`),
  CONSTRAINT `fk_meal_weight_user` FOREIGN KEY (`user_id`) REFERENCES `meal_users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE `homehub`.`video_users` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `homehub`.`video_profiles` (
  `user_id` INT NOT NULL PRIMARY KEY,
  `nickname` VARCHAR(32) NOT NULL,
  `room_id` VARCHAR(64) NOT NULL,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT `fk_video_profile_user` FOREIGN KEY (`user_id`) REFERENCES `video_users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- The dinner schema is intentionally left in place after its tables are moved.
