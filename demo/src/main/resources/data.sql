-- H2 Database Initialization Script
-- Adapted from fenix_test_db.sql for H2 database

-- Drop tables in dependency order
DROP TABLE IF EXISTS tracking_events;
DROP TABLE IF EXISTS tracking;
DROP TABLE IF EXISTS fulfillments;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS store;
DROP TABLE IF EXISTS tenant;

-- Create tenant table (if not exists)
CREATE TABLE IF NOT EXISTS tenant (
  tenant_id UUID NOT NULL,
  tenant_name VARCHAR(255) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (tenant_id),
  CONSTRAINT uk_tenant_name UNIQUE (tenant_name)
);

-- Create store table (if not exists)
CREATE TABLE IF NOT EXISTS store (
  store_id UUID NOT NULL,
  tenant_id UUID NOT NULL,
  store_code VARCHAR(100) NOT NULL,
  store_name VARCHAR(255) NOT NULL,
  platform VARCHAR(20) NOT NULL DEFAULT 'OTHER',
  timezone VARCHAR(64),
  currency CHAR(3),
  domain VARCHAR(255),
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (store_id),
  CONSTRAINT uk_store_code_per_tenant UNIQUE (tenant_id, store_code),
  CONSTRAINT fk_store_tenant FOREIGN KEY (tenant_id) REFERENCES tenant(tenant_id)
);

-- Create orders table (if not exists)
CREATE TABLE IF NOT EXISTS orders (
  order_id UUID NOT NULL,
  tenant_id UUID NOT NULL,
  store_id UUID NOT NULL,
  external_order_id VARCHAR(128) NOT NULL,
  external_order_number VARCHAR(128),
  order_status VARCHAR(20) NOT NULL DEFAULT 'CREATED',
  financial_status VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN',
  fulfillment_status VARCHAR(20) NOT NULL DEFAULT 'UNKNOWN',
  customer_email VARCHAR(320),
  order_total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  currency CHAR(3),
  order_created_at TIMESTAMP,
  order_updated_at TIMESTAMP,
  ingested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  raw_payload_json CLOB,
  PRIMARY KEY (order_id),
  CONSTRAINT uk_order_external UNIQUE (tenant_id, store_id, external_order_id),
  CONSTRAINT fk_orders_tenant FOREIGN KEY (tenant_id) REFERENCES tenant(tenant_id),
  CONSTRAINT fk_orders_store FOREIGN KEY (store_id) REFERENCES store(store_id)
);

-- Create fulfillments table (if not exists)
CREATE TABLE IF NOT EXISTS fulfillments (
  fulfillment_id UUID NOT NULL,
  tenant_id UUID NOT NULL,
  order_id UUID NOT NULL,
  external_fulfillment_id VARCHAR(128) NOT NULL,
  fulfillment_status VARCHAR(20) NOT NULL DEFAULT 'UNKNOWN',
  carrier VARCHAR(64),
  service_level VARCHAR(64),
  ship_from_location VARCHAR(255),
  shipped_at TIMESTAMP,
  delivered_at TIMESTAMP,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  raw_payload_json CLOB,
  PRIMARY KEY (fulfillment_id),
  CONSTRAINT uk_fulfillment_external UNIQUE (tenant_id, order_id, external_fulfillment_id),
  CONSTRAINT fk_fulfillments_tenant FOREIGN KEY (tenant_id) REFERENCES tenant(tenant_id),
  CONSTRAINT fk_fulfillments_order FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);

-- Create tracking table (if not exists)
CREATE TABLE IF NOT EXISTS tracking (
  tracking_id UUID NOT NULL,
  tenant_id UUID NOT NULL,
  fulfillment_id UUID NOT NULL,
  tracking_number VARCHAR(128) NOT NULL,
  tracking_url VARCHAR(1024),
  carrier VARCHAR(64),
  tracking_status VARCHAR(20) NOT NULL DEFAULT 'UNKNOWN',
  is_primary BOOLEAN NOT NULL DEFAULT FALSE,
  last_event_at TIMESTAMP,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (tracking_id),
  CONSTRAINT uk_tracking_number UNIQUE (tenant_id, tracking_number),
  CONSTRAINT fk_tracking_tenant FOREIGN KEY (tenant_id) REFERENCES tenant(tenant_id),
  CONSTRAINT fk_tracking_fulfillment FOREIGN KEY (fulfillment_id) REFERENCES fulfillments(fulfillment_id) ON DELETE CASCADE
);

