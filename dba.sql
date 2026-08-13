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
  `comentario` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci,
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
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `avaliacao`
--

LOCK TABLES `avaliacao` WRITE;
/*!40000 ALTER TABLE `avaliacao` DISABLE KEYS */;
INSERT INTO `avaliacao` VALUES (1,5,'Serviço rápido e bem-acabado.',1,1,6),(2,4,'Bom trabalho, chegou um pouco atrasado.',2,2,5),(3,5,'Estante ficou perfeita, recomendo.',3,3,7),(4,5,'Design excelente, superou expectativas.',5,4,6),(5,3,'Resolveu o problema mas demorou mais que o combinado.',6,3,5),(6,5,'Excelente acabamento na fachada.',8,2,7),(7,4,'Boa didática, ajudou bastante.',9,4,6),(8,5,'Móvel montado com muito cuidado.',11,1,7),(9,5,NULL,18,1,7),(10,5,NULL,19,1,7);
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
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'PENDENTE',
  PRIMARY KEY (`id`),
  KEY `trabalho_id` (`trabalho_id`),
  KEY `trabalhador_id` (`trabalhador_id`),
  CONSTRAINT `candidatura_ibfk_1` FOREIGN KEY (`trabalho_id`) REFERENCES `trabalho` (`id`),
  CONSTRAINT `candidatura_ibfk_2` FOREIGN KEY (`trabalhador_id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `candidatura`
--

LOCK TABLES `candidatura` WRITE;
/*!40000 ALTER TABLE `candidatura` DISABLE KEYS */;
INSERT INTO `candidatura` VALUES (1,1,6,'2026-08-15','CONCLUIDO'),(2,2,5,'2026-08-15','CONCLUIDO'),(3,3,7,'2026-08-16','CONCLUIDO'),(4,4,1,'2026-08-16','PENDENTE'),(5,5,6,'2026-08-17','CONCLUIDO'),(6,6,5,'2026-08-17','CONCLUIDO'),(7,7,2,'2026-08-18','APROVADO'),(8,7,5,'2026-08-18','REJEITADO'),(9,8,7,'2026-08-18','CONCLUIDO'),(10,9,6,'2026-08-19','CONCLUIDO'),(11,10,2,'2026-08-19','PENDENTE'),(12,11,7,'2026-08-20','CONCLUIDO'),(15,10,7,'2026-08-19','REJEITADO'),(18,4,8,'2026-08-04','PENDENTE'),(19,10,8,'2026-08-04','PENDENTE'),(20,17,7,'2026-08-11','PENDENTE'),(21,17,6,'2026-08-11','PENDENTE'),(22,16,6,'2026-08-11','REJEITADO'),(23,16,7,'2026-08-11','APROVADO'),(24,18,7,'2026-08-11','CONCLUIDO'),(25,19,7,'2026-08-11','CONCLUIDO'),(26,12,7,'2026-08-11','PENDENTE'),(27,14,7,'2026-08-11','APROVADO'),(28,20,7,'2026-08-11','PENDENTE');
/*!40000 ALTER TABLE `candidatura` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notificacao`
--

DROP TABLE IF EXISTS `notificacao`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notificacao` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `usuario_id` bigint NOT NULL,
  `trabalho_id` bigint DEFAULT NULL,
  `titulo_trabalho` varchar(150) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `mensagem` text COLLATE utf8mb4_general_ci NOT NULL,
  `lida` tinyint(1) DEFAULT '0',
  `data_criacao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `usuario_id` (`usuario_id`),
  CONSTRAINT `notificacao_ibfk_1` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notificacao`
--

LOCK TABLES `notificacao` WRITE;
/*!40000 ALTER TABLE `notificacao` DISABLE KEYS */;
INSERT INTO `notificacao` VALUES (1,7,17,'teste para avaliar novo usuario do fazfreela','O serviço \'teste para avaliar novo usuario do fazfreela\' no qual você se candidatou foi atualizado pelo contratante. Confira os novos detalhes.',1,'2026-08-11 18:19:37'),(2,6,17,'teste para avaliar novo usuario do fazfreela','O serviço \'teste para avaliar novo usuario do fazfreela\' no qual você se candidatou foi atualizado pelo contratante. Confira os novos detalhes.',1,'2026-08-11 18:19:37'),(3,7,17,'teste para avaliar novo usuario do fazfreela','O serviço \'teste para avaliar novo usuario do fazfreela\' no qual você se candidatou foi atualizado pelo contratante. Confira os novos detalhes.',1,'2026-08-11 19:34:50'),(4,6,17,'teste para avaliar novo usuario do fazfreela','O serviço \'teste para avaliar novo usuario do fazfreela\' no qual você se candidatou foi atualizado pelo contratante. Confira os novos detalhes.',1,'2026-08-11 19:34:50'),(5,2,7,'Limpeza pos festa','O serviço \'Limpeza pos festa\' no qual você se candidatou foi atualizado pelo contratante. Confira os novos detalhes.',0,'2026-08-11 19:43:03'),(6,5,7,'Limpeza pos festa','O serviço \'Limpeza pos festa\' no qual você se candidatou foi atualizado pelo contratante. Confira os novos detalhes.',0,'2026-08-11 19:43:03');
/*!40000 ALTER TABLE `notificacao` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `trabalho`
--

DROP TABLE IF EXISTS `trabalho`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `trabalho` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `titulo` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `descricao` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci,
  `cidade` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `estado` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `data_servico` timestamp NULL DEFAULT NULL,
  `valor` decimal(10,2) DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'ABERTO',
  `contratante_id` bigint DEFAULT NULL,
  `horas_jornada` int NOT NULL,
  `habilidades_exigidas` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `endereco` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `modalidade` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'PRESENCIAL',
  `vagas` int NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  KEY `contratante_id` (`contratante_id`),
  CONSTRAINT `trabalho_ibfk_1` FOREIGN KEY (`contratante_id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `trabalho`
--

LOCK TABLES `trabalho` WRITE;
/*!40000 ALTER TABLE `trabalho` DISABLE KEYS */;
INSERT INTO `trabalho` VALUES (1,'Pintura de sala e corredor','Pintura de parede de sala de estar e corredor, aproximadamente 25m². Tinta já comprada.','Londrina','PR','2026-08-15 09:00:00',220.00,'CONCLUIDO',1,4,'Pintura','Rua das Flores, 123','PRESENCIAL',1),(2,'Instalação de tomadas','Instalação de 4 tomadas novas em escritório residencial.','Londrina','PR','2026-08-15 14:00:00',150.00,'CONCLUIDO',2,3,'Eletricista','Rua das Palmeiras, 45','PRESENCIAL',1),(3,'Montagem de estante de livros','Montagem de estante grande comprada em loja online, com 5 prateleiras.','Curitiba','PR','2026-08-16 10:00:00',90.00,'CONCLUIDO',3,2,'Marcenaria, Montagem de móveis','Av. Sete de Setembro, 456','PRESENCIAL',1),(4,'Aula particular de inglês','Aulas de reforço de inglês para adolescente, nível básico, 1 sessão.','São Paulo','SP','2026-08-16 18:00:00',80.00,'ABERTO',4,2,'Idiomas','Rua Augusta, 789','REMOTO',1),(5,'Design de logotipo para loja','Criação de identidade visual (logo + paleta de cores) para pequena loja.','São Paulo','SP','2026-08-17 11:00:00',380.00,'CONCLUIDO',4,8,'Design Gráfico','Endereço não informado','REMOTO',1),(6,'Reparo de vazamento no banheiro','Vazamento na conexão da caixa acoplada, precisa de troca de peça.','Curitiba','PR','2026-08-17 15:30:00',130.00,'CONCLUIDO',3,2,'encanamento','Av. Sete de Setembro, 456','PRESENCIAL',1),(7,'Limpeza pos festa','Limpeza geral de salão de festas após evento, área de 80m².','Londrina','PR','2026-08-18 13:00:00',260.00,'ABERTO',1,5,'Limpeza','Rua das Flores, 123','PRESENCIAL',1),(8,'Pintura de fachada','Pintura externa de fachada de casa térrea, aproximadamente 60m².','Londrina','PR','2026-08-18 09:00:00',600.00,'CONCLUIDO',2,10,'Pintura','Rua das Palmeiras, 45','PRESENCIAL',1),(9,'Aula de reforço de matemática','Aula de reforço para vestibular, foco em geometria e funções.','São Paulo','SP','2026-08-19 19:00:00',70.00,'CONCLUIDO',4,2,'Educação, Matemática','Rua Augusta, 789','REMOTO',1),(10,'Instalação de chuveiro elétrico','Troca de chuveiro elétrico antigo por modelo novo já adquirido.','Curitiba','PR','2026-08-19 13:00:00',95.00,'ABERTO',3,1,'Eletricista','Av. Sete de Setembro, 456','PRESENCIAL',1),(11,'Montagem de guarda-roupa casal','Montagem de guarda-roupa de casal com espelho, 6 portas.','Londrina','PR','2026-08-20 10:00:00',180.00,'CONCLUIDO',1,3,'Marcenaria, Montagem de móveis','Rua das Flores, 123','PRESENCIAL',1),(12,'Revisão de identidade visual','Ajustes em logotipo existente e criação de variações para redes sociais.','São Paulo','SP','2026-08-20 16:00:00',200.00,'ABERTO',4,4,'Design Gráfico','Endereço não informado','REMOTO',1),(13,'teste de mesa 1 nao excluir ate 2 dias antes','isso é somente um teste para ver se o projeto funfa','Londrina','PR','2026-08-16 13:30:00',100.00,'ABERTO',1,5,'','senai celso charuri n 67 ','PRESENCIAL',1),(14,'teste de mesa 2 excluir depois da data','esse é outro teste para fins educacionais','Londrina','PR','2026-08-19 19:34:00',100.00,'EM_ANDAMENTO',1,5,'','Endereço não informado','REMOTO',1),(15,'preciso de um dev front-end','so para fazer uma tela de login e cadastro.','Atalaia','AL','2026-08-05 20:03:00',5000.00,'ABERTO',8,6,'','Rua Servula Assumção 844','REMOTO',1),(16,'Precisa-se de um eletricista','Caso de pico e queda de energia a cada 4 horas','Londrina','PR','2026-08-15 03:00:00',100.00,'EM_ANDAMENTO',1,3,'Eletricista','Gleba Jacutinga N 67 Casa 69','PRESENCIAL',1),(17,'teste para avaliar novo usuario do fazfreela','teste de mesa para avaliar novo usuario','Londrina','PR','2026-08-13 18:07:00',140.00,'ABERTO',1,3,'java, Programador Java, Desenvolvedor Frontend','gleba jacutinga n° 67 casa 69','PRESENCIAL',1),(18,'teste para avaliar novo usuario do fazfreela','usuario teste para avalaiar novo user','Londrina','PR','2026-08-12 18:51:00',120.00,'CONCLUIDO',1,3,'','gleba jacutinga n° 67 casa 69','PRESENCIAL',1),(19,'teste para avaliar novo usuario do fazfreela','descricao de minimo de 30 caracteres ','Londrina','PR','2026-08-12 18:53:00',100.00,'CONCLUIDO',1,3,'','gleba jacutinga n° 67 casa 69','PRESENCIAL',1),(20,'Serviço geral freelance','Trabalho pontual para profissional autônomo sem requisitos específicos.\r\n','Londrina','PR','2026-08-18 19:55:00',100.00,'ABERTO',1,1,'','gleba jacutinga n° 67 casa 69','PRESENCIAL',1);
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
  `nome` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `senha` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `cidade` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `estado` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `nota_media` decimal(3,2) DEFAULT '0.00',
  `habilidades` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `pretensao_valor_hora` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,'pedro','ps@gmail.com','@teste123','Londrina','PR',4.20,'Eletricista, Programador Java, Desenvolvedor Web, Desenvolvedor Frontend, QA',NULL),(2,'Marcos Aurélio Santos','marcos.santos@email.com','senha123','Londrina','PR',4.80,'pintura, eletrica',25.00),(3,'Juliana Pereira Costa','juliana.costa@email.com','senha123','Curitiba','PR',4.50,'encanamento',NULL),(4,'Ricardo Almeida Souza','ricardo.souza@email.com','senha123','São Paulo','SP',4.90,'UI/UX',25.00),(5,'peranha','sss@gmail.com','@teste123',NULL,NULL,0.00,NULL,NULL),(6,'luis','fifo@gmmail.com','@senha9090','Londrina','PR',0.00,'',NULL),(7,'pes','pes@as.com','@senha9090','Londrina','PR',5.00,'',NULL),(8,'Luiz ','luiz@gmail.com','12345678*',NULL,NULL,0.00,NULL,NULL);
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

-- Dump completed on 2026-08-13 14:39:01
