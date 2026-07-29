CREATE DATABASE  IF NOT EXISTS `fazfreela` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `fazfreela`;
-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: fazfreela
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `avaliacao`
--

DROP TABLE IF EXISTS `avaliacao`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `avaliacao` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nota` int NOT NULL,
  `comentario` text COLLATE utf8mb4_general_ci,
  `trabalho_id` bigint DEFAULT NULL,
  `avaliador_id` bigint DEFAULT NULL,
  `avaliado_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `trabalho_id` (`trabalho_id`),
  KEY `avaliador_id` (`avaliador_id`),
  KEY `avaliado_id` (`avaliado_id`),
  CONSTRAINT `avaliacao_ibfk_1` FOREIGN KEY (`trabalho_id`) REFERENCES `trabalho` (`id`),
  CONSTRAINT `avaliacao_ibfk_2` FOREIGN KEY (`avaliador_id`) REFERENCES `usuario` (`id`),
  CONSTRAINT `avaliacao_ibfk_3` FOREIGN KEY (`avaliado_id`) REFERENCES `usuario` (`id`),
  CONSTRAINT `avaliacao_chk_1` CHECK (((`nota` >= 1) and (`nota` <= 5)))
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `avaliacao`
--

LOCK TABLES `avaliacao` WRITE;
/*!40000 ALTER TABLE `avaliacao` DISABLE KEYS */;
INSERT INTO `avaliacao` VALUES (1,5,NULL,1,1,1),(2,5,NULL,4,2,1),(3,5,NULL,5,3,1),(4,5,NULL,6,3,1),(5,1,NULL,3,2,1);
/*!40000 ALTER TABLE `avaliacao` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `candidatura`
--

DROP TABLE IF EXISTS `candidatura`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `candidatura` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `trabalho_id` bigint DEFAULT NULL,
  `trabalhador_id` bigint DEFAULT NULL,
  `data_candidatura` date DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_general_ci DEFAULT 'PENDENTE',
  PRIMARY KEY (`id`),
  KEY `trabalho_id` (`trabalho_id`),
  KEY `trabalhador_id` (`trabalhador_id`),
  CONSTRAINT `candidatura_ibfk_1` FOREIGN KEY (`trabalho_id`) REFERENCES `trabalho` (`id`),
  CONSTRAINT `candidatura_ibfk_2` FOREIGN KEY (`trabalhador_id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `candidatura`
--

LOCK TABLES `candidatura` WRITE;
/*!40000 ALTER TABLE `candidatura` DISABLE KEYS */;
INSERT INTO `candidatura` VALUES (1,1,1,'2026-06-27','CONCLUIDO'),(3,5,1,'2026-07-02','CONCLUIDO'),(4,4,1,'2026-07-02','CONCLUIDO'),(5,6,1,'2026-07-02','CONCLUIDO'),(7,3,1,'2026-07-04','CONCLUIDO'),(10,11,4,'2026-07-04','APROVADO');
/*!40000 ALTER TABLE `candidatura` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `trabalho`
--

DROP TABLE IF EXISTS `trabalho`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `trabalho` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `titulo` varchar(150) COLLATE utf8mb4_general_ci NOT NULL,
  `descricao` text COLLATE utf8mb4_general_ci,
  `cidade` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `estado` varchar(2) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `data_servico` timestamp NULL DEFAULT NULL,
  `valor` decimal(10,2) DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_general_ci DEFAULT 'ABERTO',
  `contratante_id` bigint DEFAULT NULL,
  `horas_jornada` int NOT NULL,
  `habilidades_exigidas` varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
  `endereco` varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `contratante_id` (`contratante_id`),
  CONSTRAINT `trabalho_ibfk_1` FOREIGN KEY (`contratante_id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `trabalho`
--

LOCK TABLES `trabalho` WRITE;
/*!40000 ALTER TABLE `trabalho` DISABLE KEYS */;
INSERT INTO `trabalho` VALUES (1,'Montagem de guarda-roupa','Preciso montar um guarda-roupa de casal comprado em loja de móveis. Manual em mãos, ferramentas eu forneço.','Londrina','PR','2026-07-05 12:00:00',120.00,'CONCLUIDO',1,0,'','Endereço não informado'),(2,'Pintura de quarto infantil','Pintar um quarto de aproximadamente 12m². Tinta já comprada, cor azul claro.','Londrina','PR','2026-07-10 11:00:00',350.00,'ABERTO',1,0,'','Endereço não informado'),(3,'Instalação de chuveiro elétrico','Troca de chuveiro elétrico que parou de funcionar. Tenho o produto novo, só falta instalar.','Curitiba','PR','2026-07-02 17:00:00',90.00,'CONCLUIDO',2,0,'','Endereço não informado'),(4,'Limpeza pós-obra','Apartamento de 2 quartos recém reformado, precisa de limpeza pesada antes da mudança.','Curitiba','PR','2026-07-08 10:30:00',280.00,'CONCLUIDO',2,0,'','Endereço não informado'),(5,'Aulas particulares de matemática','Aulas de reforço para aluno do 9º ano, 2x por semana durante um mês.','São Paulo','SP','2026-07-01 19:00:00',60.00,'CONCLUIDO',3,0,'','Endereço não informado'),(6,'Conserto de vazamento na cozinha','Vazamento embaixo da pia da cozinha, parece ser na conexão do sifão.','São Paulo','SP','2026-06-29 13:00:00',150.00,'CONCLUIDO',3,6,'encanamento','Endereço não informado'),(7,'Montagem de móveis de escritório','Mesa, cadeira e estante para home office, tudo ainda na caixa.','São Paulo','SP','2026-07-12 16:00:00',200.00,'ABERTO',3,0,'','Endereço não informado'),(8,'Jardinagem e poda de árvores','Poda de 3 árvores no quintal e limpeza geral do jardim.','Londrina','PR','2026-07-15 11:00:00',180.00,'ABERTO',1,0,'','Endereço não informado'),(9,'reforma','aa','Londrina','PR','2026-07-30 16:30:00',100.00,'ABERTO',1,5,'pintura, eletrica, encanamento','Endereço não informado'),(11,'tata','etetete','Londrina','PR','2026-07-20 03:01:00',1000.00,'EM_ANDAMENTO',1,20,'UI/UX','Endereço não informado');
/*!40000 ALTER TABLE `trabalho` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nome` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `senha` varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
  `cidade` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `estado` varchar(2) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `nota_media` decimal(3,2) DEFAULT '0.00',
  `habilidades` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `pretensao_valor_hora` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,'pedro','ps@gmail.com','@teste123','Londrina','PR',4.20,NULL,NULL),(2,'Marcos Aurélio Santos','marcos.santos@email.com','senha123','Londrina','PR',4.80,'',25.00),(3,'Juliana Pereira Costa','juliana.costa@email.com','senha123','Curitiba','PR',4.50,NULL,NULL),(4,'Ricardo Almeida Souza','ricardo.souza@email.com','senha123','São Paulo','SP',4.90,'UI/UX',25.00);
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-07-29 15:04:03
