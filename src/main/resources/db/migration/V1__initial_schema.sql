CREATE TABLE `device_custom` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `width` smallint(4) unsigned NOT NULL,
  `height` smallint(4) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE `device_model` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(30) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `device_standard` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `width` smallint(4) unsigned NOT NULL,
  `height` smallint(4) unsigned NOT NULL,
  `ppi` smallint(3) unsigned NOT NULL,
  `year` smallint(4) unsigned NOT NULL,
  `model_id` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`),
  KEY `device_model_fk` (`model_id`),
  CONSTRAINT `device_model_fk` FOREIGN KEY (`model_id`) REFERENCES `device_model` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `session` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `start_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE `session_data` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `session_id` int(11) NOT NULL DEFAULT '0',
  `device_standard_id` int(11) DEFAULT NULL,
  `device_custom_id` int(11) DEFAULT NULL,
  `book_pages` int(6) NOT NULL DEFAULT '0',
  `book_file_size` bigint(20) NOT NULL DEFAULT '0',
  `upload_start_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `workbench_open_time` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `chk_session_data_device` CHECK ((`device_standard_id` IS NULL) <> (`device_custom_id` IS NULL)),
  KEY `device_fk` (`device_standard_id`),
  KEY `session_fk` (`session_id`),
  KEY `device_custom_fk` (`device_custom_id`),
  CONSTRAINT `FK3xbmqhlb1lt0jmcjcfe4t9cce` FOREIGN KEY (`device_standard_id`) REFERENCES `device_standard` (`id`),
  CONSTRAINT `device_custom_fk` FOREIGN KEY (`device_custom_id`) REFERENCES `device_custom` (`id`),
  CONSTRAINT `session_fk` FOREIGN KEY (`session_id`) REFERENCES `session` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `workbench_mode` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE `download_data` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `workbench_mode_id` int(11) NOT NULL DEFAULT '0',
  `session_data_id` int(11) NOT NULL DEFAULT '0',
  `time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `crops_taken` int(7) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `session_data_fk` (`session_data_id`),
  KEY `workbench_mode_fk` (`workbench_mode_id`),
  CONSTRAINT `session_data_fk` FOREIGN KEY (`session_data_id`) REFERENCES `session_data` (`id`),
  CONSTRAINT `workbench_mode_fk` FOREIGN KEY (`workbench_mode_id`) REFERENCES `workbench_mode` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE `feedback_submission` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `email_address` varchar(255) NOT NULL,
  `message` varchar(500) NOT NULL,
  `date_time_submitted` datetime(6) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
