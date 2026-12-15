-- One-time data-preserving migration for the previous dinner schema.
-- Back up the MySQL volume before running. This moves the existing meal tables;
-- it does not drop the old dinner schema or copy meal credentials into video.
CREATE DATABASE IF NOT EXISTS `homehub` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

ALTER TABLE `dinner`.`dishes` DROP FOREIGN KEY `fk_dish_restaurant`;
ALTER TABLE `dinner`.`restaurants` DROP FOREIGN KEY `fk_restaurant_user`;
ALTER TABLE `dinner`.`weight_records` DROP FOREIGN KEY `fk_weight_user`;

RENAME TABLE
  `dinner`.`users` TO `homehub`.`meal_users`,
  `dinner`.`restaurants` TO `homehub`.`meal_restaurants`,
  `dinner`.`dishes` TO `homehub`.`meal_dishes`,
  `dinner`.`weight_records` TO `homehub`.`meal_weight_records`;

ALTER TABLE `homehub`.`meal_restaurants`
  ADD CONSTRAINT `fk_meal_restaurant_user` FOREIGN KEY (`user_id`) REFERENCES `meal_users`(`id`) ON DELETE CASCADE;
ALTER TABLE `homehub`.`meal_dishes`
  ADD CONSTRAINT `fk_meal_dish_restaurant` FOREIGN KEY (`restaurant_id`) REFERENCES `meal_restaurants`(`id`) ON DELETE CASCADE;
ALTER TABLE `homehub`.`meal_weight_records`
  ADD CONSTRAINT `fk_meal_weight_user` FOREIGN KEY (`user_id`) REFERENCES `meal_users`(`id`) ON DELETE CASCADE;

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
