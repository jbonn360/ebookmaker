-- MySQL dump 10.16  Distrib 10.1.48-MariaDB, for debian-linux-gnu (x86_64)
--
-- Host: localhost    Database: ebookmakerdb
-- ------------------------------------------------------
-- Server version	10.1.48-MariaDB-0ubuntu0.18.04.1

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `device_custom`
--

DROP TABLE IF EXISTS `device_custom`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `device_custom` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `width` smallint(4) unsigned NOT NULL,
  `height` smallint(4) unsigned NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `device_standard`
--

DROP TABLE IF EXISTS `device_standard`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `device_standard` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `width` smallint(4) unsigned NOT NULL,
  `height` smallint(4) unsigned NOT NULL,
  `ppi` smallint(3) unsigned NOT NULL,
  `year` smallint(4) unsigned NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `download_data`
--

DROP TABLE IF EXISTS `download_data`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `download_data` (
  `id` int(11) NOT NULL,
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
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `feedback_submission`
--

DROP TABLE IF EXISTS `feedback_submission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `feedback_submission` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `email_address` varchar(255) NOT NULL,
  `message` varchar(500) NOT NULL,
  `date_time_submitted` datetime(6) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=359 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `hibernate_sequence`
--

DROP TABLE IF EXISTS `hibernate_sequence`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hibernate_sequence` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `session`
--

DROP TABLE IF EXISTS `session`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `session` (
  `id` int(11) NOT NULL,
  `start_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `session_data`
--

DROP TABLE IF EXISTS `session_data`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `session_data` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `session_id` int(11) NOT NULL DEFAULT '0',
  `device_standard_id` int(11) DEFAULT NULL,
  `device_custom_id` int(11) DEFAULT NULL,
  `book_pages` int(6) NOT NULL DEFAULT '0',
  `book_file_size` bigint(20) NOT NULL DEFAULT '0',
  `upload_start_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `workbench_open_time` timestamp NULL DEFAULT '0000-00-00 00:00:00',
  `custom_device_id` int(11) DEFAULT NULL,
  `standard_device_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `device_fk` (`device_standard_id`),
  KEY `session_fk` (`session_id`),
  KEY `device_custom_fk` (`device_custom_id`),
  KEY `FKetqerd8q4lclfb3hiuwu8trdt` (`custom_device_id`),
  KEY `FKqnch6gvrcm5gwm2e3now505go` (`standard_device_id`),
  CONSTRAINT `FKetqerd8q4lclfb3hiuwu8trdt` FOREIGN KEY (`custom_device_id`) REFERENCES `device_custom` (`id`),
  CONSTRAINT `FKqnch6gvrcm5gwm2e3now505go` FOREIGN KEY (`standard_device_id`) REFERENCES `device_standard` (`id`),
  CONSTRAINT `device_custom_fk` FOREIGN KEY (`device_custom_id`) REFERENCES `device_custom` (`id`),
  CONSTRAINT `device_fk` FOREIGN KEY (`device_standard_id`) REFERENCES `device_standard` (`id`),
  CONSTRAINT `session_fk` FOREIGN KEY (`session_id`) REFERENCES `session` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=652 DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`darrow`@`localhost`*/ /*!50003 TRIGGER insert_one_device_type_not_null BEFORE INSERT ON ebookmakerdb.session_data 
FOR EACH ROW BEGIN
  IF (NEW.device_standard_id IS NULL AND NEW.device_custom_id IS NULL) THEN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = '\'device_standard_id\' and \'device_custom_id\' cannot both be null';
  END IF;
  IF (NEW.device_standard_id IS NOT NULL AND NEW.device_custom_id IS NOT NULL) THEN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = '\'device_standard_id\' and \'device_custom_id\' cannot both be populated';
  END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`darrow`@`localhost`*/ /*!50003 TRIGGER update_one_device_type_not_null BEFORE UPDATE ON ebookmakerdb.session_data 
FOR EACH ROW BEGIN
  IF (NEW.device_standard_id IS NULL AND NEW.device_custom_id IS NULL) THEN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = '\'device_standard_id\' and \'device_custom_id\' cannot both be null';
  END IF;
  IF (NEW.device_standard_id IS NOT NULL AND NEW.device_custom_id IS NOT NULL) THEN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = '\'device_standard_id\' and \'device_custom_id\' cannot both be populated';
  END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `session_data_download_data`
--

DROP TABLE IF EXISTS `session_data_download_data`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `session_data_download_data` (
  `session_data_id` int(11) NOT NULL,
  `download_data_id` int(11) NOT NULL,
  UNIQUE KEY `UK_dv3c36a4iu873rpeb472109qq` (`download_data_id`),
  KEY `FKhfgcsek850u3xq8saniypkvb3` (`session_data_id`),
  CONSTRAINT `FKhfgcsek850u3xq8saniypkvb3` FOREIGN KEY (`session_data_id`) REFERENCES `session_data` (`id`),
  CONSTRAINT `FKqu2tn4hxa1cncxuhaq69h7w3b` FOREIGN KEY (`download_data_id`) REFERENCES `download_data` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `session_session_data`
--

DROP TABLE IF EXISTS `session_session_data`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `session_session_data` (
  `session_id` int(11) NOT NULL,
  `session_data_id` int(11) NOT NULL,
  UNIQUE KEY `UK_j8rny7889qq7ml8yc68ywuv6` (`session_data_id`),
  KEY `FKgowi23b05qj8udj84t1gx8qer` (`session_id`),
  CONSTRAINT `FKffyfpsoprvblbt3fsgwob51ax` FOREIGN KEY (`session_data_id`) REFERENCES `session_data` (`id`),
  CONSTRAINT `FKgowi23b05qj8udj84t1gx8qer` FOREIGN KEY (`session_id`) REFERENCES `session` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `workbench_mode`
--

DROP TABLE IF EXISTS `workbench_mode`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `workbench_mode` (
  `id` int(11) NOT NULL,
  `name` varchar(50) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2021-11-03 22:36:07
