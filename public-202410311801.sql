-- MySQL dump 10.13  Distrib 8.0.19, for Win64 (x86_64)
--
-- Host: localhost    Database: agents-builder
-- ------------------------------------------------------
-- Server version	8.0.12

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `application`
--

DROP TABLE IF EXISTS `application`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application` (
                               `create_time` datetime DEFAULT NULL,
                               `update_time` datetime DEFAULT NULL,
                               `create_by` bigint(20) DEFAULT NULL,
                               `update_by` bigint(20) DEFAULT NULL,
                               `id` bigint(20) NOT NULL AUTO_INCREMENT,
                               `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                               `description` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                               `prologue` varchar(4096) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                               `dialogue_number` int(11) DEFAULT NULL,
                               `dataset_setting` json DEFAULT NULL,
                               `model_setting` json DEFAULT NULL,
                               `problem_optimization` tinyint(1) DEFAULT NULL,
                               `model_id` bigint(20) DEFAULT NULL,
                               `icon` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                               `type` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                               `work_flow` json DEFAULT NULL,
                               `model_params_setting` json DEFAULT NULL,
                               `stt_model_id` bigint(20) DEFAULT NULL,
                               `stt_model_enable` tinyint(1) DEFAULT NULL,
                               `tts_model_id` bigint(20) DEFAULT NULL,
                               `tts_model_enable` tinyint(1) DEFAULT NULL,
                               `tts_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                               `problem_optimization_prompt` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
                               PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application`
--

LOCK TABLES `application` WRITE;
/*!40000 ALTER TABLE `application` DISABLE KEYS */;
/*!40000 ALTER TABLE `application` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_access_token`
--

DROP TABLE IF EXISTS `application_access_token`;
-- `agents-builder`.application_access_token definition

CREATE TABLE `application_access_token` (
                                            `create_time` datetime DEFAULT NULL,
                                            `update_time` datetime DEFAULT NULL,
                                            `create_by` bigint(20) DEFAULT NULL,
                                            `update_by` bigint(20) DEFAULT NULL,
                                            `application_id` bigint(20) NOT NULL,
                                            `access_token` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                                            `is_active` tinyint(1) DEFAULT '1',
                                            `access_num` int(11) DEFAULT '0',
                                            `white_active` tinyint(1) DEFAULT '0',
                                            `white_list` json DEFAULT NULL,
                                            `show_source` tinyint(1) DEFAULT '1',
                                            PRIMARY KEY (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_access_token`
--

LOCK TABLES `application_access_token` WRITE;
/*!40000 ALTER TABLE `application_access_token` DISABLE KEYS */;
/*!40000 ALTER TABLE `application_access_token` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_api_key`
--

DROP TABLE IF EXISTS `application_api_key`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application_api_key` (
                                       `create_time` datetime DEFAULT NULL,
                                       `update_time` datetime DEFAULT NULL,
                                       `create_by` bigint(20) DEFAULT NULL,
                                       `update_by` bigint(20) DEFAULT NULL,
                                       `id` bigint(20) NOT NULL,
                                       `secret_key` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                                       `is_active` tinyint(1) DEFAULT NULL,
                                       `application_id` bigint(20) DEFAULT NULL,
                                       `allow_cross_domain` tinyint(1) DEFAULT NULL,
                                       `cross_domain_list` json NOT NULL,
                                       PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_api_key`
--

LOCK TABLES `application_api_key` WRITE;
/*!40000 ALTER TABLE `application_api_key` DISABLE KEYS */;
/*!40000 ALTER TABLE `application_api_key` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_chat`
--

DROP TABLE IF EXISTS `application_chat`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application_chat` (
                                    `create_time` datetime DEFAULT NULL,
                                    `update_time` datetime DEFAULT NULL,
                                    `create_by` bigint(20) DEFAULT NULL,
                                    `update_by` bigint(20) DEFAULT NULL,
                                    `id` bigint(20) NOT NULL,
                                    `abstract` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                                    `application_id` bigint(20) DEFAULT NULL,
                                    `client_id` bigint(20) DEFAULT NULL,
                                    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_chat`
--

LOCK TABLES `application_chat` WRITE;
/*!40000 ALTER TABLE `application_chat` DISABLE KEYS */;
/*!40000 ALTER TABLE `application_chat` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_chat_record`
--

DROP TABLE IF EXISTS `application_chat_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application_chat_record` (
                                           `create_time` datetime DEFAULT NULL,
                                           `update_time` datetime DEFAULT NULL,
                                           `create_by` bigint(20) DEFAULT NULL,
                                           `update_by` bigint(20) DEFAULT NULL,
                                           `id` bigint(20) NOT NULL,
                                           `vote_status` int(11) DEFAULT NULL,
                                           `problem_text` text COLLATE utf8mb4_unicode_ci NOT NULL,
                                           `answer_text` text COLLATE utf8mb4_unicode_ci NOT NULL,
                                           `message_tokens` int(11) DEFAULT NULL,
                                           `answer_tokens` int(11) DEFAULT NULL,
                                           `cost` int(11) DEFAULT NULL,
                                           `details` json NOT NULL,
                                           `improve_paragraph_id_list` json NOT NULL,
                                           `run_time` double DEFAULT NULL,
                                           `index` int(11) DEFAULT NULL,
                                           `chat_id` bigint(20) DEFAULT NULL,
                                           PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_chat_record`
--

LOCK TABLES `application_chat_record` WRITE;
/*!40000 ALTER TABLE `application_chat_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `application_chat_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_dataset_mapping`
--

DROP TABLE IF EXISTS `application_dataset_mapping`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application_dataset_mapping` (
                                               `create_time` datetime DEFAULT NULL,
                                               `update_time` datetime DEFAULT NULL,
                                               `create_by` bigint(20) DEFAULT NULL,
                                               `update_by` bigint(20) DEFAULT NULL,
                                               `id` bigint(20) NOT NULL,
                                               `application_id` bigint(20) DEFAULT NULL,
                                               `dataset_id` bigint(20) DEFAULT NULL,
                                               PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_dataset_mapping`
--

LOCK TABLES `application_dataset_mapping` WRITE;
/*!40000 ALTER TABLE `application_dataset_mapping` DISABLE KEYS */;
/*!40000 ALTER TABLE `application_dataset_mapping` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_public_access_client`
--

DROP TABLE IF EXISTS `application_public_access_client`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application_public_access_client` (
                                                    `create_time` datetime DEFAULT NULL,
                                                    `update_time` datetime DEFAULT NULL,
                                                    `create_by` bigint(20) DEFAULT NULL,
                                                    `update_by` bigint(20) DEFAULT NULL,
                                                    `id` bigint(20) NOT NULL,
                                                    `access_num` int(11) DEFAULT NULL,
                                                    `intraday_access_num` int(11) DEFAULT NULL,
                                                    `application_id` bigint(20) DEFAULT NULL,
                                                    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_public_access_client`
--

LOCK TABLES `application_public_access_client` WRITE;
/*!40000 ALTER TABLE `application_public_access_client` DISABLE KEYS */;
/*!40000 ALTER TABLE `application_public_access_client` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_work_flow_version`
--

DROP TABLE IF EXISTS `application_work_flow_version`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application_work_flow_version` (
                                                 `create_time` datetime DEFAULT NULL,
                                                 `update_time` datetime DEFAULT NULL,
                                                 `create_by` bigint(20) DEFAULT NULL,
                                                 `update_by` bigint(20) DEFAULT NULL,
                                                 `id` bigint(20) NOT NULL,
                                                 `work_flow` json DEFAULT NULL,
                                                 `application_id` bigint(20) DEFAULT NULL,
                                                 PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_work_flow_version`
--

LOCK TABLES `application_work_flow_version` WRITE;
/*!40000 ALTER TABLE `application_work_flow_version` DISABLE KEYS */;
/*!40000 ALTER TABLE `application_work_flow_version` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dataset`
--

DROP TABLE IF EXISTS `dataset`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dataset` (
                           `create_time` datetime DEFAULT NULL,
                           `update_time` datetime DEFAULT NULL,
                           `create_by` bigint(20) DEFAULT NULL,
                           `update_by` bigint(20) DEFAULT NULL,
                           `id` bigint(20) NOT NULL,
                           `name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                           `description` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                           `type` int(11) DEFAULT NULL,
                           `meta` json NOT NULL,
                           `embedding_mode_id` bigint(20) DEFAULT NULL,
                           PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dataset`
--

LOCK TABLES `dataset` WRITE;
/*!40000 ALTER TABLE `dataset` DISABLE KEYS */;
/*!40000 ALTER TABLE `dataset` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `document`
--

DROP TABLE IF EXISTS `document`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `document` (
                            `create_time` datetime DEFAULT NULL,
                            `update_time` datetime DEFAULT NULL,
                            `create_by` bigint(20) DEFAULT NULL,
                            `update_by` bigint(20) DEFAULT NULL,
                            `id` bigint(20) NOT NULL,
                            `name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                            `char_length` int(11) DEFAULT NULL,
                            `status` int(11) DEFAULT NULL,
                            `is_active` tinyint(1) DEFAULT NULL,
                            `type` int(11) DEFAULT NULL,
                            `meta` json NOT NULL,
                            `dataset_id` bigint(20) DEFAULT NULL,
                            `hit_handling_method` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                            `directly_return_similarity` double DEFAULT NULL,
                            PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `document`
--

LOCK TABLES `document` WRITE;
/*!40000 ALTER TABLE `document` DISABLE KEYS */;
/*!40000 ALTER TABLE `document` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `embedding`
--

DROP TABLE IF EXISTS `embedding`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `embedding` (
                             `id` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
                             `source_id` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
                             `source_type` varchar(5) COLLATE utf8mb4_unicode_ci NOT NULL,
                             `is_active` tinyint(1) NOT NULL,
                             `embedding` blob NOT NULL,
                             `meta` json NOT NULL,
                             `dataset_id` bigint(20) NOT NULL,
                             `document_id` bigint(20) NOT NULL,
                             `paragraph_id` bigint(20) NOT NULL,
                             `search_vector` text COLLATE utf8mb4_unicode_ci NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `embedding`
--

LOCK TABLES `embedding` WRITE;
/*!40000 ALTER TABLE `embedding` DISABLE KEYS */;
/*!40000 ALTER TABLE `embedding` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `file`
--

DROP TABLE IF EXISTS `file`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `file` (
                        `create_time` datetime DEFAULT NULL,
                        `update_time` datetime DEFAULT NULL,
                        `create_by` bigint(20) NOT NULL,
                        `update_by` bigint(20) NOT NULL,
                        `id` bigint(20) NOT NULL,
                        `file_name` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL,
                        `loid` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `file`
--

LOCK TABLES `file` WRITE;
/*!40000 ALTER TABLE `file` DISABLE KEYS */;
/*!40000 ALTER TABLE `file` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `function_lib`
--

DROP TABLE IF EXISTS `function_lib`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `function_lib` (
                                `create_time` datetime DEFAULT NULL,
                                `update_time` datetime DEFAULT NULL,
                                `create_by` bigint(20) DEFAULT NULL,
                                `update_by` bigint(20) DEFAULT NULL,
                                `id` bigint(20) NOT NULL,
                                `name` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                                `desc` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                                `code` text COLLATE utf8mb4_unicode_ci NOT NULL,
                                `input_field_list` json NOT NULL,
                                `is_active` tinyint(1) DEFAULT NULL,
                                `permission_type` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                                PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `function_lib`
--

LOCK TABLES `function_lib` WRITE;
/*!40000 ALTER TABLE `function_lib` DISABLE KEYS */;
/*!40000 ALTER TABLE `function_lib` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `image`
--

DROP TABLE IF EXISTS `image`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `image` (
                         `create_time` datetime DEFAULT NULL,
                         `update_time` datetime DEFAULT NULL,
                         `create_by` bigint(20) DEFAULT NULL,
                         `update_by` bigint(20) DEFAULT NULL,
                         `id` bigint(20) NOT NULL,
                         `image` blob,
                         `image_name` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                         PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `image`
--

LOCK TABLES `image` WRITE;
/*!40000 ALTER TABLE `image` DISABLE KEYS */;
/*!40000 ALTER TABLE `image` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `model`
--

DROP TABLE IF EXISTS `model`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `model` (
                         `create_time` datetime DEFAULT NULL,
                         `update_time` datetime DEFAULT NULL,
                         `create_by` bigint(20) DEFAULT NULL,
                         `update_by` bigint(20) DEFAULT NULL,
                         `id` bigint(20) NOT NULL,
                         `name` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                         `model_type` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                         `model_name` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                         `provider` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                         `credential` text COLLATE utf8mb4_unicode_ci NOT NULL,
                         `meta` json NOT NULL,
                         `status` int(11) DEFAULT NULL,
                         `permission_type` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                         PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `model`
--

LOCK TABLES `model` WRITE;
/*!40000 ALTER TABLE `model` DISABLE KEYS */;
/*!40000 ALTER TABLE `model` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `paragraph`
--

DROP TABLE IF EXISTS `paragraph`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `paragraph` (
                             `create_time` datetime DEFAULT NULL,
                             `update_time` datetime DEFAULT NULL,
                             `create_by` bigint(20) DEFAULT NULL,
                             `update_by` bigint(20) DEFAULT NULL,
                             `id` bigint(20) NOT NULL,
                             `content` text COLLATE utf8mb4_unicode_ci NOT NULL,
                             `title` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                             `status` int(11) DEFAULT NULL,
                             `hit_num` int(11) DEFAULT NULL,
                             `is_active` tinyint(1) DEFAULT NULL,
                             `dataset_id` bigint(20) DEFAULT NULL,
                             `document_id` bigint(20) DEFAULT NULL,
                             PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `paragraph`
--

LOCK TABLES `paragraph` WRITE;
/*!40000 ALTER TABLE `paragraph` DISABLE KEYS */;
/*!40000 ALTER TABLE `paragraph` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `problem`
--

DROP TABLE IF EXISTS `problem`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `problem` (
                           `create_time` datetime DEFAULT NULL,
                           `update_time` datetime DEFAULT NULL,
                           `create_by` bigint(20) DEFAULT NULL,
                           `update_by` bigint(20) DEFAULT NULL,
                           `id` bigint(20) NOT NULL,
                           `content` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                           `hit_num` int(11) DEFAULT NULL,
                           `dataset_id` bigint(20) DEFAULT NULL,
                           PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `problem`
--

LOCK TABLES `problem` WRITE;
/*!40000 ALTER TABLE `problem` DISABLE KEYS */;
/*!40000 ALTER TABLE `problem` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `problem_paragraph_mapping`
--

DROP TABLE IF EXISTS `problem_paragraph_mapping`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `problem_paragraph_mapping` (
                                             `create_time` datetime DEFAULT NULL,
                                             `update_time` datetime DEFAULT NULL,
                                             `create_by` bigint(20) DEFAULT NULL,
                                             `update_by` bigint(20) DEFAULT NULL,
                                             `id` bigint(20) NOT NULL,
                                             `dataset_id` bigint(20) DEFAULT NULL,
                                             `document_id` bigint(20) DEFAULT NULL,
                                             `paragraph_id` bigint(20) DEFAULT NULL,
                                             `problem_id` bigint(20) DEFAULT NULL,
                                             PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `problem_paragraph_mapping`
--

LOCK TABLES `problem_paragraph_mapping` WRITE;
/*!40000 ALTER TABLE `problem_paragraph_mapping` DISABLE KEYS */;
/*!40000 ALTER TABLE `problem_paragraph_mapping` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `system_setting`
--

DROP TABLE IF EXISTS `system_setting`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `system_setting` (
                                  `create_time` datetime DEFAULT NULL,
                                  `update_time` datetime DEFAULT NULL,
                                  `create_by` bigint(20) DEFAULT NULL,
                                  `update_by` bigint(20) DEFAULT NULL,
                                  `type` int(11) NOT NULL,
                                  `meta` json NOT NULL,
                                  `id` bigint(20) NOT NULL,
                                  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `system_setting`
--

LOCK TABLES `system_setting` WRITE;
/*!40000 ALTER TABLE `system_setting` DISABLE KEYS */;
/*!40000 ALTER TABLE `system_setting` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `team`
--

DROP TABLE IF EXISTS `team`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `team` (
                        `create_time` datetime DEFAULT NULL,
                        `update_time` datetime DEFAULT NULL,
                        `create_by` bigint(20) DEFAULT NULL,
                        `update_by` bigint(20) DEFAULT NULL,
                        `user_id` bigint(20) NOT NULL,
                        `name` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                        PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `team`
--

LOCK TABLES `team` WRITE;
/*!40000 ALTER TABLE `team` DISABLE KEYS */;
/*!40000 ALTER TABLE `team` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `team_member`
--

DROP TABLE IF EXISTS `team_member`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `team_member` (
                               `id` bigint(20) NOT NULL,
                               `team_id` bigint(20) DEFAULT NULL,
                               `user_id` bigint(20) DEFAULT NULL,
                               PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `team_member`
--

LOCK TABLES `team_member` WRITE;
/*!40000 ALTER TABLE `team_member` DISABLE KEYS */;
/*!40000 ALTER TABLE `team_member` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `team_member_permission`
--

DROP TABLE IF EXISTS `team_member_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `team_member_permission` (
                                          `id` bigint(20) NOT NULL,
                                          `auth_target_type` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                                          `target` binary(16) DEFAULT NULL,
                                          `operate` json NOT NULL,
                                          `member_id` binary(16) DEFAULT NULL,
                                          PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `team_member_permission`
--

LOCK TABLES `team_member_permission` WRITE;
/*!40000 ALTER TABLE `team_member_permission` DISABLE KEYS */;
/*!40000 ALTER TABLE `team_member_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
                        `id` bigint(20) NOT NULL,
                        `email` varchar(254) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                        `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                        `nick_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                        `username` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                        `password` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                        `role` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                        `is_active` tinyint(1) DEFAULT NULL,
                        `create_time` datetime DEFAULT NULL,
                        `update_time` datetime DEFAULT NULL,
                        `create_by` bigint(20) DEFAULT NULL,
                        `update_by` bigint(20) DEFAULT NULL,
                        `source` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'agents-builder'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2024-11-01 14:21:52
