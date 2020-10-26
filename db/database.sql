-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Server version:               10.4.12-MariaDB - mariadb.org binary distribution
-- Server OS:                    Win64
-- HeidiSQL Version:             10.2.0.5599
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;


-- Dumping database structure for ebookmakerdb
DROP DATABASE IF EXISTS `ebookmakerdb`;
CREATE DATABASE IF NOT EXISTS `ebookmakerdb` /*!40100 DEFAULT CHARACTER SET latin1 */;
USE `ebookmakerdb`;

-- Dumping structure for table ebookmakerdb.device
DROP TABLE IF EXISTS `device`;
CREATE TABLE IF NOT EXISTS `device` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Data exporting was unselected.

-- Dumping structure for table ebookmakerdb.download_data
DROP TABLE IF EXISTS `download_data`;
CREATE TABLE IF NOT EXISTS `download_data` (
  `id` int(11) NOT NULL,
  `workbench_mode_id` int(11) NOT NULL DEFAULT 0,
  `session_data_id` int(11) NOT NULL DEFAULT 0,
  `time` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `crops_taken` int(7) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `session_data_fk` (`session_data_id`),
  KEY `workbench_mode_fk` (`workbench_mode_id`),
  CONSTRAINT `session_data_fk` FOREIGN KEY (`session_data_id`) REFERENCES `session_data` (`id`),
  CONSTRAINT `workbench_mode_fk` FOREIGN KEY (`workbench_mode_id`) REFERENCES `workbench_mode` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

-- Data exporting was unselected.

-- Dumping structure for table ebookmakerdb.hibernate_sequence
DROP TABLE IF EXISTS `hibernate_sequence`;
CREATE TABLE IF NOT EXISTS `hibernate_sequence` (
  `next_not_cached_value` bigint(21) NOT NULL,
  `minimum_value` bigint(21) NOT NULL,
  `maximum_value` bigint(21) NOT NULL,
  `start_value` bigint(21) NOT NULL COMMENT 'start value when sequences is created or value if RESTART is used',
  `increment` bigint(21) NOT NULL COMMENT 'increment value',
  `cache_size` bigint(21) unsigned NOT NULL,
  `cycle_option` tinyint(1) unsigned NOT NULL COMMENT '0 if no cycles are allowed, 1 if the sequence should begin a new cycle when maximum_value is passed',
  `cycle_count` bigint(21) NOT NULL COMMENT 'How many cycles have been done'
) ENGINE=InnoDB SEQUENCE=1;

-- Data exporting was unselected.

-- Dumping structure for table ebookmakerdb.session
DROP TABLE IF EXISTS `session`;
CREATE TABLE IF NOT EXISTS `session` (
  `id` int(11) NOT NULL,
  `start_time` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

-- Data exporting was unselected.

-- Dumping structure for table ebookmakerdb.session_data
DROP TABLE IF EXISTS `session_data`;
CREATE TABLE IF NOT EXISTS `session_data` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `session_id` int(11) NOT NULL DEFAULT 0,
  `device_id` int(11) NOT NULL DEFAULT 0,
  `book_pages` int(6) NOT NULL DEFAULT 0,
  `book_size_kb` decimal(12,2) NOT NULL DEFAULT 0.00,
  `upload_start_time` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `workbench_open_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  `device_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `device_fk` (`device_id`),
  KEY `session_fk` (`session_id`),
  CONSTRAINT `device_fk` FOREIGN KEY (`device_id`) REFERENCES `device` (`id`),
  CONSTRAINT `session_fk` FOREIGN KEY (`session_id`) REFERENCES `session` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Data exporting was unselected.

-- Dumping structure for table ebookmakerdb.workbench_mode
DROP TABLE IF EXISTS `workbench_mode`;
CREATE TABLE IF NOT EXISTS `workbench_mode` (
  `id` int(11) NOT NULL,
  `name` varchar(50) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

-- Data exporting was unselected.

/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IF(@OLD_FOREIGN_KEY_CHECKS IS NULL, 1, @OLD_FOREIGN_KEY_CHECKS) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
