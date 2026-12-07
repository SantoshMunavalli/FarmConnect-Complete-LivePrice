CREATE DATABASE IF NOT EXISTS farmconnect;
USE farmconnect;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  full_name VARCHAR(120) NOT NULL,
  mobile VARCHAR(10) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS farmer_profiles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL UNIQUE,
  email VARCHAR(180),
  location VARCHAR(160),
  address VARCHAR(255),
  CONSTRAINT fk_farmer_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS buyer_profiles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL UNIQUE,
  email VARCHAR(180),
  location VARCHAR(160),
  address VARCHAR(255),
  CONSTRAINT fk_buyer_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS crop_listings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  farmer_id BIGINT NOT NULL,
  crop_name VARCHAR(80) NOT NULL,
  quantity_kg DECIMAL(12,2) NOT NULL,
  quality VARCHAR(1) NOT NULL,
  location VARCHAR(160) NOT NULL,
  price_per_kg DECIMAL(12,2) NOT NULL,
  available BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_crop_name (crop_name),
  INDEX idx_crop_available (available),
  CONSTRAINT fk_crop_farmer FOREIGN KEY (farmer_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  buyer_id BIGINT NOT NULL,
  farmer_id BIGINT NOT NULL,
  crop_listing_id BIGINT NOT NULL,
  quantity_kg DECIMAL(12,2) NOT NULL,
  price_per_kg DECIMAL(12,2) NOT NULL,
  total_amount DECIMAL(14,2) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_order_buyer (buyer_id),
  INDEX idx_order_farmer (farmer_id),
  CONSTRAINT fk_order_buyer FOREIGN KEY (buyer_id) REFERENCES users(id),
  CONSTRAINT fk_order_farmer FOREIGN KEY (farmer_id) REFERENCES users(id),
  CONSTRAINT fk_order_crop FOREIGN KEY (crop_listing_id) REFERENCES crop_listings(id)
);

CREATE TABLE IF NOT EXISTS crop_price_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  crop_name VARCHAR(80) NOT NULL,
  market_name VARCHAR(160),
  market_location VARCHAR(160),
  price_per_kg DECIMAL(12,2) NOT NULL,
  observed_on DATE NOT NULL,
  source VARCHAR(255),
  INDEX idx_price_crop_date (crop_name, observed_on)
);
