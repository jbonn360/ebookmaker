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
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Dumping data for table `device_model`
--

LOCK TABLES `device_model` WRITE;
/*!40000 ALTER TABLE `device_model` DISABLE KEYS */;
INSERT INTO `device_model` VALUES (1,'Kindle Paperwhite'),(2,'Kindle Oasis'),(3,'Kindle Basic '),(4,'Kindle'),(5,'Kindle Paperwhite Kids');
/*!40000 ALTER TABLE `device_model` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `device_standard`
--

LOCK TABLES `device_standard` WRITE;
/*!40000 ALTER TABLE `device_standard` DISABLE KEYS */;
INSERT INTO `device_standard` VALUES (1,'Kindle Paperwhite 5 (2021)',1230,1650,300,2021,1),(2,'Kindle Oasis 3 (2019)',1264,1680,300,2019,2),(3,'Kindle Basic 3 (2019)',600,800,167,2019,3),(4,'Kindle Paperwhite Kids (2019)',600,800,167,2019,5),(9,'Kindle Paperwhite 4 (2018)',1072,1448,300,2018,1),(10,'Kindle Paperwhite 3 (2015)',1072,1448,300,2015,1),(11,'Kindle Paperwhite 2 (2013)',1072,1448,300,2012,1),(12,'Kindle Paperwhite 1 (2012)',758,1024,212,2012,1),(13,'Kindle (2012)',758,1024,212,2012,4),(14,'Kindle (2011)',600,800,167,2011,4),(15,'Kindle Oasis 2 (2017)',1264,1680,300,2017,2);
/*!40000 ALTER TABLE `device_standard` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `workbench_mode`
--

LOCK TABLES `workbench_mode` WRITE;
/*!40000 ALTER TABLE `workbench_mode` DISABLE KEYS */;
INSERT INTO `workbench_mode` VALUES (2,'Overlaid'),(1,'Page-by-page');
/*!40000 ALTER TABLE `workbench_mode` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2021-11-07 23:59:28
