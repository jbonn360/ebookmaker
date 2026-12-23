INSERT INTO `device_model` (`id`, `name`) VALUES (1,'Kindle Paperwhite'),(2,'Kindle Oasis'),(3,'Kindle Basic '),(4,'Kindle'),(5,'Kindle Paperwhite Kids');

INSERT INTO `device_standard` (`id`, `name`, `width`, `height`, `ppi`, `year`, `model_id`) VALUES (1,'Kindle Paperwhite 5 (2021)',1230,1650,300,2021,1),(2,'Kindle Oasis 3 (2019)',1264,1680,300,2019,2),(3,'Kindle Basic 3 (2019)',600,800,167,2019,3),(4,'Kindle Paperwhite Kids (2019)',600,800,167,2019,5),(9,'Kindle Paperwhite 4 (2018)',1072,1448,300,2018,1),(10,'Kindle Paperwhite 3 (2015)',1072,1448,300,2015,1),(11,'Kindle Paperwhite 2 (2013)',1072,1448,300,2012,1),(12,'Kindle Paperwhite 1 (2012)',758,1024,212,2012,1),(13,'Kindle (2012)',758,1024,212,2012,4),(14,'Kindle (2011)',600,800,167,2011,4),(15,'Kindle Oasis 2 (2017)',1264,1680,300,2017,2);

INSERT INTO `workbench_mode` (`id`, `name`) VALUES (2,'Overlaid'),(1,'Page-by-page');
