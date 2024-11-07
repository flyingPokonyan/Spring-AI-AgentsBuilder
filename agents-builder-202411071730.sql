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
  `dialogue_number` int(11) DEFAULT '0',
  `dataset_setting` json DEFAULT NULL,
  `model_setting` json DEFAULT NULL,
  `problem_optimization` tinyint(1) DEFAULT NULL,
  `model_id` bigint(20) DEFAULT NULL,
  `icon` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `type` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'SIMPLE',
  `work_flow` json DEFAULT NULL,
  `model_params_setting` json DEFAULT NULL,
  `stt_model_id` bigint(20) DEFAULT NULL,
  `stt_model_enable` tinyint(1) DEFAULT '-1',
  `tts_model_id` bigint(20) DEFAULT NULL,
  `tts_model_enable` tinyint(1) DEFAULT '-1',
  `tts_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'BROWSER',
  `problem_optimization_prompt` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1852641946750160898 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application`
--

LOCK TABLES `application` WRITE;
/*!40000 ALTER TABLE `application` DISABLE KEYS */;
INSERT INTO `application` VALUES ('2024-11-02 17:20:35','2024-11-06 11:41:58',1,1,1852641946750160897,'111','111','您好，我是 MaxKB 小助手，您可以向我提出 MaxKB 使用问题。\n- MaxKB 主要功能有什么？\n- MaxKB 支持哪些大语言模型？\n- MaxKB 支持哪些文档类型？',NULL,'{\"topN\": 3, \"searchMode\": \"embedding\", \"similarity\": 0.6, \"noReferencesSetting\": {\"value\": \"{question}\", \"status\": \"ai_questioning\"}, \"maxParagraphCharNumber\": 5000}','{\"prompt\": \"已知信息：\\n{data}\\n回答要求：\\n- 请使用简洁且专业的语言来回答用户的问题。\\n- 如果你不知道答案，请回答“没有在知识库中查找到相关信息，建议咨询相关技术支持或参考官方文档进行操作”。\\n- 避免提及你是从已知信息中获得的知识。\\n- 请保证答案与已知信息中描述的一致。\\n- 请使用 Markdown 语法优化答案的格式。\\n- 已知信息中的图片、链接地址和脚本语言请直接返回。\\n- 请使用与问题相同的语言来回答。\\n问题：\\n{question}\", \"system\": \"\", \"noReferencesPrompt\": \"{question}\"}',-1,1853725263570526210,NULL,'SIMPLE',NULL,'{\"topK\": null, \"topP\": null, \"maxTokens\": 800, \"chatOptions\": {\"topK\": null, \"topP\": null, \"model\": \"\", \"maxTokens\": 800, \"temperature\": 1.0, \"stopSequences\": [], \"presencePenalty\": null, \"frequencyPenalty\": null}, \"temperature\": 1.0}',NULL,-1,NULL,-1,'BROWSER',NULL);
/*!40000 ALTER TABLE `application` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_access_token`
--

DROP TABLE IF EXISTS `application_access_token`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application_access_token` (
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `create_by` bigint(20) DEFAULT NULL,
  `update_by` bigint(20) DEFAULT NULL,
  `application_id` bigint(20) NOT NULL,
  `access_token` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT '1',
  `access_num` int(11) DEFAULT '100',
  `white_active` tinyint(1) DEFAULT '-1',
  `white_list` json DEFAULT NULL,
  `show_source` tinyint(1) DEFAULT '-1',
  PRIMARY KEY (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_access_token`
--

LOCK TABLES `application_access_token` WRITE;
/*!40000 ALTER TABLE `application_access_token` DISABLE KEYS */;
INSERT INTO `application_access_token` VALUES ('2024-11-02 17:20:35','2024-11-02 17:48:20',1,1,1852641946750160897,'8d319daa04534b72a5cf048b70e64a3a',1,100,-1,NULL,-1);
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
  `is_active` tinyint(1) DEFAULT '1',
  `application_id` bigint(20) DEFAULT NULL,
  `allow_cross_domain` tinyint(1) DEFAULT NULL,
  `cross_domain_list` json DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_api_key`
--

LOCK TABLES `application_api_key` WRITE;
/*!40000 ALTER TABLE `application_api_key` DISABLE KEYS */;
INSERT INTO `application_api_key` VALUES ('2024-11-02 17:24:48','2024-11-02 17:25:12',1,1,1852643005920972801,'03dc8b1f265d4bf4bcee9f6d17f88b8e',1,1852641946750160897,-1,NULL);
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
INSERT INTO `application_chat` VALUES ('2024-11-02 19:40:55','2024-11-02 19:40:55',1,1,1852677260298428419,NULL,1852641946750160897,1852677260298428418),('2024-11-06 11:04:12','2024-11-06 11:04:12',1,1,1853996778383736834,NULL,1852641946750160897,1853996778383736833),('2024-11-06 11:16:49','2024-11-06 11:16:49',1,1,1853999953455202306,NULL,1852641946750160897,1853999953455202305),('2024-11-06 11:42:02','2024-11-06 11:42:02',1,1,1854006296933146627,NULL,1852641946750160897,1854006296933146626),('2024-11-06 12:24:59','2024-11-06 12:24:59',1,1,1854017108099833857,NULL,1852641946750160897,1854017108095639554),('2024-11-06 15:03:02','2024-11-06 15:03:02',1,1,1854056879765446659,NULL,1852641946750160897,1854056879765446658);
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
  `vote_status` int(11) DEFAULT '-1',
  `problem_text` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `answer_text` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `message_tokens` int(11) DEFAULT '0',
  `answer_tokens` int(11) DEFAULT '0',
  `cost` int(11) DEFAULT '0',
  `details` json DEFAULT NULL,
  `improve_paragraph_id_list` json DEFAULT NULL,
  `run_time` double DEFAULT '0',
  `record_index` int(11) DEFAULT NULL,
  `chat_id` bigint(20) DEFAULT NULL,
  `application_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_chat_record`
--

LOCK TABLES `application_chat_record` WRITE;
/*!40000 ALTER TABLE `application_chat_record` DISABLE KEYS */;
INSERT INTO `application_chat_record` VALUES ('2024-11-06 17:07:18','2024-11-06 17:07:18',NULL,NULL,1854088152017805314,-1,'你好','你好！有什么可以帮助你的吗？',0,0,0,NULL,NULL,-0.685,NULL,1854056879765446659,NULL),('2024-11-06 17:16:33','2024-11-06 17:16:33',NULL,NULL,1854090325351051265,-1,'hello','Hello! How can I assist you today?',0,0,0,NULL,NULL,-37.448,NULL,1854056879765446659,NULL),('2024-11-06 17:19:32','2024-11-06 17:19:32',NULL,NULL,1854091061120053250,-1,'hello','Hello! How can I help you today?',0,0,0,NULL,NULL,-41.311,NULL,1854056879765446659,NULL),('2024-11-06 17:21:33','2024-11-06 17:21:33',NULL,NULL,1854091736704901121,-1,'hello','Hello! How can I assist you today?',0,0,0,NULL,NULL,-1.135,NULL,1854056879765446659,NULL),('2024-11-06 17:22:35','2024-11-06 17:22:35',NULL,NULL,1854091994470031361,-1,'Hello','Hello! How can I help you today?',0,0,0,NULL,NULL,1.093,NULL,1854056879765446659,NULL),('2024-11-06 17:35:20','2024-11-06 17:35:20',NULL,NULL,1854092203187056642,-1,'Hello','Hello again! Is there something specific you would like to talk about or ask about?',0,0,0,NULL,NULL,716.346,NULL,1854056879765446659,NULL),('2024-11-06 17:36:04','2024-11-06 17:36:04',NULL,NULL,1854095390602178562,-1,'hello','Hello! How can I assist you today?',0,0,0,NULL,NULL,1.112,NULL,1854056879765446659,NULL),('2024-11-06 17:53:37','2024-11-06 17:53:37',NULL,NULL,1854099803278516226,-1,'今天天气怎么样','我目前无法获取实时天气信息。你可以查看当地的天气预报或者访问气象网站来获取最新的天气情况。如果你告诉我你所在的城市，我可以提供一些一般性的气候信息或者帮助你找到获取天气信息的方法。',0,0,0,NULL,NULL,2.024,NULL,1854056879765446659,NULL);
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
  `access_num` int(11) DEFAULT '1',
  `intraday_access_num` int(11) DEFAULT '1',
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
  `type` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT '0',
  `meta` json DEFAULT NULL,
  `embedding_mode_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dataset`
--

LOCK TABLES `dataset` WRITE;
/*!40000 ALTER TABLE `dataset` DISABLE KEYS */;
INSERT INTO `dataset` VALUES ('2024-11-05 17:26:58','2024-11-05 17:26:58',1,1,1853730708406161410,'测试','测试','0',NULL,1853724781552721921);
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
  `char_length` int(11) DEFAULT '0',
  `status` int(11) DEFAULT '0',
  `is_active` tinyint(1) DEFAULT '1',
  `type` int(11) DEFAULT '0',
  `meta` json DEFAULT NULL,
  `dataset_id` bigint(20) DEFAULT NULL,
  `hit_handling_method` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'optimization',
  `directly_return_similarity` double DEFAULT '0.9',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `document`
--

LOCK TABLES `document` WRITE;
/*!40000 ALTER TABLE `document` DISABLE KEYS */;
INSERT INTO `document` VALUES ('2024-11-05 17:34:22','2024-11-05 17:56:22',1,1,1853732576851132417,'123',0,0,1,0,NULL,1853730708406161410,'optimization',0.9);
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
  `is_active` tinyint(1) DEFAULT '1',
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
  `credential` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  `meta` json DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'SUCCESS',
  `permission_type` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `model`
--

LOCK TABLES `model` WRITE;
/*!40000 ALTER TABLE `model` DISABLE KEYS */;
INSERT INTO `model` VALUES ('2024-11-05 17:03:23','2024-11-05 17:03:23',1,1,1853724781552721921,'embed','EMBEDDING','text-embedding-v2','model_qwen_provider','{\"api_key\":\"sk-4dc19b246ce44fa1a51e862b50a69d9a\",\"api_base\":\"https://dashscope.aliyuncs.com/compatible-mode\"}',NULL,'SUCCESS','PRIVATE'),('2024-11-05 17:05:18','2024-11-05 17:05:18',1,1,1853725263570526210,'qwen2.5-32b-i','LLM','qwen2.5-32b-instruct','model_qwen_provider','{\"api_key\":\"sk-4dc19b246ce44fa1a51e862b50a69d9a\",\"api_base\":\"https://dashscope.aliyuncs.com/compatible-mode\"}',NULL,'SUCCESS','PRIVATE');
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
  `status` int(11) DEFAULT '1',
  `hit_num` int(11) DEFAULT '0',
  `is_active` tinyint(1) DEFAULT '1',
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
  `hit_num` int(11) DEFAULT '0',
  `dataset_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `problem`
--

LOCK TABLES `problem` WRITE;
/*!40000 ALTER TABLE `problem` DISABLE KEYS */;
INSERT INTO `problem` VALUES ('2024-11-05 17:30:18','2024-11-05 17:54:56',1,1,1853731556192423938,'1112',0,1853730708406161410);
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
-- Table structure for table `secure_invoke_record`
--

DROP TABLE IF EXISTS `secure_invoke_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `secure_invoke_record` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id',
  `secure_invoke_json` json NOT NULL COMMENT '请求快照参数json',
  `status` tinyint(8) NOT NULL COMMENT '状态 1待执行 2已失败',
  `next_retry_time` datetime(3) NOT NULL COMMENT '下一次重试的时间',
  `retry_times` int(11) NOT NULL COMMENT '已经重试的次数',
  `max_retry_times` int(11) NOT NULL COMMENT '最大重试次数',
  `fail_reason` text COMMENT '执行失败的堆栈',
  `create_time` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `update_time` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_next_retry_time` (`next_retry_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='本地消息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `secure_invoke_record`
--

LOCK TABLES `secure_invoke_record` WRITE;
/*!40000 ALTER TABLE `secure_invoke_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `secure_invoke_record` ENABLE KEYS */;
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
  `target` bigint(20) DEFAULT NULL,
  `operate` json NOT NULL,
  `member_id` bigint(20) DEFAULT NULL,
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
  `is_active` tinyint(1) DEFAULT '1',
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
INSERT INTO `user` VALUES (1,NULL,NULL,'admin','admin','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2','ADMIN',1,NULL,NULL,NULL,NULL,NULL);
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

-- Dump completed on 2024-11-07 17:30:43
