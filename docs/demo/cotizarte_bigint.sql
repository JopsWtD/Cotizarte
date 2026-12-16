CREATE DATABASE  IF NOT EXISTS `CotizArte` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `CotizArte`;
-- MySQL dump 10.13  Distrib 8.4.11, for Linux (x86_64)
--
-- Host: 127.0.0.1    Database: CotizArte
-- ------------------------------------------------------
-- Server version	8.4.13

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
-- Table structure for table `addresses`
--

DROP TABLE IF EXISTS `addresses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `addresses` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `customer_id` bigint NOT NULL,
  `raw_address` varchar(200) NOT NULL,
  `alias` varchar(50) DEFAULT NULL,
  `landmark` text,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_addresses_customer_id` (`customer_id`,`id`),
  CONSTRAINT `fk_addresses_customers` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `availability_slots`
--

DROP TABLE IF EXISTS `availability_slots`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `availability_slots` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bakery_id` bigint NOT NULL,
  `start_datetime` datetime NOT NULL,
  `end_datetime` datetime NOT NULL,
  `status` enum('AVAILABLE','RESERVED','BLOCKED') NOT NULL DEFAULT 'AVAILABLE',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_availability_slots_datetime` (`bakery_id`,`start_datetime`,`end_datetime`),
  UNIQUE KEY `uq_availabilityslots_bakery_id` (`bakery_id`,`id`),
  CONSTRAINT `fk_availabilityslots_bakeries` FOREIGN KEY (`bakery_id`) REFERENCES `bakeries` (`id`),
  CONSTRAINT `chk_availabilityslots_correct_datetime` CHECK ((`start_datetime` < `end_datetime`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `bakeries`
--

DROP TABLE IF EXISTS `bakeries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bakeries` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `admin_id` bigint NOT NULL,
  `name` varchar(150) NOT NULL,
  `logo` varchar(255) DEFAULT NULL,
  `address` varchar(200) DEFAULT NULL,
  `phone` varchar(20) NOT NULL,
  `description` text,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  KEY `fk_bakeries_bakeryadmins` (`admin_id`),
  CONSTRAINT `fk_bakeries_bakeryadmins` FOREIGN KEY (`admin_id`) REFERENCES `bakery_admins` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `bakery_admins`
--

DROP TABLE IF EXISTS `bakery_admins`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bakery_admins` (
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`user_id`),
  CONSTRAINT `fk_bakeryadmins_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bakery_id` bigint NOT NULL,
  `name` varchar(70) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_categories_bakery_name` (`bakery_id`,`name`),
  UNIQUE KEY `uq_categories_bakery_id` (`bakery_id`,`id`),
  CONSTRAINT `fk_categories_bakeries` FOREIGN KEY (`bakery_id`) REFERENCES `bakeries` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `customers`
--

DROP TABLE IF EXISTS `customers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customers` (
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`user_id`),
  CONSTRAINT `fk_customers_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `ingredients`
--

DROP TABLE IF EXISTS `ingredients`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ingredients` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bakery_id` bigint NOT NULL,
  `name` varchar(100) NOT NULL,
  `measurement_unit` enum('GRAMS','UNIT') NOT NULL,
  `grams_per_unit` decimal(6,2) DEFAULT NULL,
  `stock` decimal(10,4) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_ingredients_bakery_name` (`bakery_id`,`name`),
  CONSTRAINT `fk_ingredients_bakeries` FOREIGN KEY (`bakery_id`) REFERENCES `bakeries` (`id`),
  CONSTRAINT `chk_ingredients_correct_measurement` CHECK ((((`measurement_unit` = _utf8mb4'GRAMS') and (`grams_per_unit` is null)) or ((`measurement_unit` = _utf8mb4'UNIT') and (`grams_per_unit` is not null) and (`grams_per_unit` > 0)))),
  CONSTRAINT `chk_ingredients_positive_stock` CHECK ((`stock` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `invoice_details`
--

DROP TABLE IF EXISTS `invoice_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `invoice_details` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `invoice_id` bigint NOT NULL,
  `product_variant_id` bigint NOT NULL,
  `description` varchar(200) NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` decimal(12,2) NOT NULL,
  `subtotal` decimal(12,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_invoicedetails_invoices` (`invoice_id`),
  KEY `fk_invoicedetails_productvariants` (`product_variant_id`),
  CONSTRAINT `fk_invoicedetails_invoices` FOREIGN KEY (`invoice_id`) REFERENCES `invoices` (`id`),
  CONSTRAINT `fk_invoicedetails_productvariants` FOREIGN KEY (`product_variant_id`) REFERENCES `product_variants` (`id`),
  CONSTRAINT `chk_invoicedetails_correct_subtotal` CHECK ((`subtotal` = (`quantity` * `unit_price`))),
  CONSTRAINT `chk_invoicedetails_positive_quantity` CHECK ((`quantity` > 0)),
  CONSTRAINT `chk_invoicedetails_positive_unit_price` CHECK ((`unit_price` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `invoices`
--

DROP TABLE IF EXISTS `invoices`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `invoices` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `bakery_id` bigint NOT NULL,
  `invoice_number` varchar(30) NOT NULL,
  `total_amount` decimal(12,2) NOT NULL,
  `payment_status` enum('PENDING','PAID','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `issued_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `paid_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_invoices_order` (`order_id`),
  UNIQUE KEY `uq_invoice_number` (`bakery_id`,`invoice_number`),
  KEY `fk_invoices_orders` (`bakery_id`,`order_id`),
  CONSTRAINT `fk_invoices_bakeries` FOREIGN KEY (`bakery_id`) REFERENCES `bakeries` (`id`),
  CONSTRAINT `fk_invoices_orders` FOREIGN KEY (`bakery_id`, `order_id`) REFERENCES `orders` (`bakery_id`, `id`),
  CONSTRAINT `chk_invoices_correct_paid_at` CHECK (((`paid_at` is null) or (`issued_at` <= `paid_at`))),
  CONSTRAINT `chk_invoices_payment_date` CHECK ((((`payment_status` = _utf8mb4'PENDING') and (`paid_at` is null)) or ((`payment_status` = _utf8mb4'PAID') and (`paid_at` is not null)) or (`payment_status` = _utf8mb4'CANCELLED'))),
  CONSTRAINT `chk_invoices_positive_total_amount` CHECK ((`total_amount` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_details`
--

DROP TABLE IF EXISTS `order_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_details` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `product_variant_id` bigint NOT NULL,
  `unit_price` decimal(12,2) NOT NULL,
  `quantity` int NOT NULL,
  `units_per_variant` int NOT NULL,
  `final_weight` decimal(10,2) NOT NULL,
  `subtotal` decimal(12,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_orderdetails_orders` (`order_id`),
  KEY `fk_orderdetails_productvariants` (`product_variant_id`),
  CONSTRAINT `fk_orderdetails_orders` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `fk_orderdetails_productvariants` FOREIGN KEY (`product_variant_id`) REFERENCES `product_variants` (`id`),
  CONSTRAINT `chk_orderdetails_correct_subtotal` CHECK ((`subtotal` = (`quantity` * `unit_price`))),
  CONSTRAINT `chk_orderdetails_positive_price` CHECK ((`unit_price` >= 0)),
  CONSTRAINT `chk_orderdetails_positive_unitpervariant` CHECK ((`units_per_variant` > 0)),
  CONSTRAINT `chk_orderdetails_positive_weight` CHECK ((`final_weight` > 0)),
  CONSTRAINT `chk_orderdetails_positivequantity` CHECK ((`quantity` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `customer_id` bigint NOT NULL,
  `bakery_id` bigint NOT NULL,
  `address_id` bigint NOT NULL,
  `availability_slot_id` bigint NOT NULL,
  `status` enum('PENDING','IN_PROGRESS','READY','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `total_amount` decimal(12,2) NOT NULL,
  `delivery_address` varchar(200) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_orders_availabilityslot` (`availability_slot_id`),
  UNIQUE KEY `uq_orders_bakery_id` (`bakery_id`,`id`),
  KEY `fk_orders_addresses` (`customer_id`,`address_id`),
  KEY `fk_orders_availabilityslots` (`bakery_id`,`availability_slot_id`),
  CONSTRAINT `fk_orders_addresses` FOREIGN KEY (`customer_id`, `address_id`) REFERENCES `addresses` (`customer_id`, `id`),
  CONSTRAINT `fk_orders_availabilityslots` FOREIGN KEY (`bakery_id`, `availability_slot_id`) REFERENCES `availability_slots` (`bakery_id`, `id`),
  CONSTRAINT `fk_orders_bakeries` FOREIGN KEY (`bakery_id`) REFERENCES `bakeries` (`id`),
  CONSTRAINT `fk_orders_customers` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`user_id`),
  CONSTRAINT `chk_orders_positive_totalamount` CHECK ((`total_amount` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `product_variants`
--

DROP TABLE IF EXISTS `product_variants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_variants` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `size_id` bigint DEFAULT NULL,
  `recipe_id` bigint NOT NULL,
  `name` varchar(70) NOT NULL,
  `weight` decimal(10,2) DEFAULT NULL,
  `units` int NOT NULL DEFAULT '1',
  `price` decimal(12,2) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_productvariants_product_name` (`product_id`,`name`),
  KEY `fk_productvariants_sizes` (`size_id`),
  KEY `fk_productvariants_recipes` (`recipe_id`),
  CONSTRAINT `fk_productvariants_products` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `fk_productvariants_recipes` FOREIGN KEY (`recipe_id`) REFERENCES `recipes` (`id`),
  CONSTRAINT `fk_productvariants_sizes` FOREIGN KEY (`size_id`) REFERENCES `sizes` (`id`),
  CONSTRAINT `chk_productvariants_correct_weight` CHECK ((((`size_id` is null) and (`weight` is not null) and (`weight` > 0)) or ((`size_id` is not null) and (`weight` is null)))),
  CONSTRAINT `chk_productvariants_positive_price` CHECK ((`price` >= 0)),
  CONSTRAINT `chk_productvariants_positive_units` CHECK ((`units` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bakery_id` bigint NOT NULL,
  `category_id` bigint NOT NULL,
  `name` varchar(60) NOT NULL,
  `description` varchar(300) DEFAULT NULL,
  `image_url` varchar(500) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_products_bakery_name` (`bakery_id`,`name`),
  KEY `fk_products_categories` (`bakery_id`,`category_id`),
  CONSTRAINT `fk_products_bakeries` FOREIGN KEY (`bakery_id`) REFERENCES `bakeries` (`id`),
  CONSTRAINT `fk_products_categories` FOREIGN KEY (`bakery_id`, `category_id`) REFERENCES `categories` (`bakery_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `recipe_details`
--

DROP TABLE IF EXISTS `recipe_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recipe_details` (
  `recipe_id` bigint NOT NULL,
  `ingredient_id` bigint NOT NULL,
  `quantity` decimal(10,4) NOT NULL,
  PRIMARY KEY (`recipe_id`,`ingredient_id`),
  KEY `fk_recipedetails_ingredients` (`ingredient_id`),
  CONSTRAINT `fk_recipedetails_ingredients` FOREIGN KEY (`ingredient_id`) REFERENCES `ingredients` (`id`),
  CONSTRAINT `fk_recipedetails_recipes` FOREIGN KEY (`recipe_id`) REFERENCES `recipes` (`id`),
  CONSTRAINT `chk_recipedetails_positive_quantity` CHECK ((`quantity` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `recipes`
--

DROP TABLE IF EXISTS `recipes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recipes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bakery_id` bigint NOT NULL,
  `name` varchar(150) NOT NULL,
  `waste_percentage` decimal(5,2) NOT NULL DEFAULT '0.00',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_recipes_bakery_name` (`bakery_id`,`name`),
  CONSTRAINT `fk_recipes_bakeries` FOREIGN KEY (`bakery_id`) REFERENCES `bakeries` (`id`),
  CONSTRAINT `chk_recipes_correct_waste_percentage` CHECK (((`waste_percentage` >= 0) and (`waste_percentage` <= 20)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `sizes`
--

DROP TABLE IF EXISTS `sizes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sizes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bakery_id` bigint NOT NULL,
  `name` varchar(100) NOT NULL,
  `weight` decimal(10,2) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_sizes_bakery_name` (`bakery_id`,`name`),
  CONSTRAINT `fk_sizes_bakeries` FOREIGN KEY (`bakery_id`) REFERENCES `bakeries` (`id`),
  CONSTRAINT `chk_sizes_positive_weight` CHECK ((`weight` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(150) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `first_name` varchar(40) NOT NULL,
  `middle_name` varchar(40) DEFAULT NULL,
  `surname` varchar(40) NOT NULL,
  `second_surname` varchar(40) DEFAULT NULL,
  `phone` varchar(20) NOT NULL,
  `role` enum('CUSTOMER','BAKERY_ADMIN') NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-12 12:47:34
