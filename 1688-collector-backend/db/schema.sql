CREATE TABLE IF NOT EXISTS products (
  id BIGSERIAL PRIMARY KEY,
  source VARCHAR(50) NOT NULL,
  source_product_id VARCHAR(100) NOT NULL,
  source_url TEXT NOT NULL,
  canonical_url TEXT,
  title_cn TEXT NOT NULL,
  shop_name VARCHAR(255),
  shop_login_id VARCHAR(255),
  shop_company_name VARCHAR(255),
  shop_location VARCHAR(255),
  shop_years VARCHAR(50),
  price_min NUMERIC(10, 2),
  price_max NUMERIC(10, 2),
  display_price VARCHAR(100),
  currency VARCHAR(10) DEFAULT 'CNY',
  min_order_quantity INT,
  sold_count_text VARCHAR(100),
  repurchase_rate_text VARCHAR(100),
  raw_json JSONB NOT NULL,
  created_at TIMESTAMPTZ DEFAULT NOW(),
  updated_at TIMESTAMPTZ DEFAULT NOW(),
  UNIQUE(source, source_product_id)
);

CREATE TABLE IF NOT EXISTS product_images (
  id BIGSERIAL PRIMARY KEY,
  product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
  image_url TEXT NOT NULL,
  image_type VARCHAR(50) NOT NULL,
  sku_value TEXT,
  sort_order INT DEFAULT 0,
  created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_product_images_product_id ON product_images(product_id);
CREATE INDEX IF NOT EXISTS idx_product_images_type ON product_images(image_type);

CREATE TABLE IF NOT EXISTS product_skus (
  id BIGSERIAL PRIMARY KEY,
  product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
  source_sku_id VARCHAR(100),
  sku_name TEXT,
  attributes JSONB,
  price NUMERIC(10, 2),
  stock INT,
  image_url TEXT,
  weight_gram INT,
  length_cm NUMERIC(10, 2),
  width_cm NUMERIC(10, 2),
  height_cm NUMERIC(10, 2),
  volume_cm3 NUMERIC(12, 3),
  created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_product_skus_product_id ON product_skus(product_id);

CREATE TABLE IF NOT EXISTS product_attributes (
  id BIGSERIAL PRIMARY KEY,
  product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
  attr_name VARCHAR(255) NOT NULL,
  attr_value TEXT,
  created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_product_attributes_product_id ON product_attributes(product_id);

CREATE TABLE IF NOT EXISTS prompt_templates (
  id BIGSERIAL PRIMARY KEY,
  template_key VARCHAR(100) NOT NULL UNIQUE,
  template_type VARCHAR(50) NOT NULL,
  name VARCHAR(255) NOT NULL,
  content TEXT NOT NULL,
  variables JSONB DEFAULT '[]'::jsonb,
  is_enabled BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMPTZ DEFAULT NOW(),
  updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_prompt_templates_type ON prompt_templates(template_type);

CREATE TABLE IF NOT EXISTS ozon_categories (
  id BIGSERIAL PRIMARY KEY,
  category_name TEXT NOT NULL UNIQUE,
  title_requirements TEXT,
  correct_examples TEXT,
  incorrect_examples TEXT,
  created_at TIMESTAMPTZ DEFAULT NOW(),
  updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_ozon_categories_name ON ozon_categories USING gin (to_tsvector('simple', category_name));

CREATE TABLE IF NOT EXISTS product_workspaces (
  id BIGSERIAL PRIMARY KEY,
  product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
  selected_sku_id VARCHAR(100),
  ozon_category_id BIGINT REFERENCES ozon_categories(id) ON DELETE SET NULL,
  translated_title_ru TEXT,
  ozon_category TEXT,
  ozon_category_requirements TEXT,
  ozon_examples TEXT,
  ozon_bad_examples TEXT,
  usage_scene TEXT,
  target_audience TEXT,
  product_facts TEXT,
  extra_details TEXT,
  generated_title TEXT,
  generated_description TEXT,
  created_at TIMESTAMPTZ DEFAULT NOW(),
  updated_at TIMESTAMPTZ DEFAULT NOW(),
  UNIQUE(product_id)
);

CREATE TABLE IF NOT EXISTS product_image_selections (
  id BIGSERIAL PRIMARY KEY,
  product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
  image_url TEXT NOT NULL,
  is_selected BOOLEAN DEFAULT FALSE,
  image_role VARCHAR(50) DEFAULT 'secondary',
  template_key VARCHAR(100) DEFAULT 'ozon_secondary_image',
  user_note TEXT,
  prompt_text TEXT,
  sort_order INT DEFAULT 0,
  created_at TIMESTAMPTZ DEFAULT NOW(),
  updated_at TIMESTAMPTZ DEFAULT NOW(),
  UNIQUE(product_id, image_url)
);

CREATE INDEX IF NOT EXISTS idx_product_image_selections_product_id ON product_image_selections(product_id);

CREATE TABLE IF NOT EXISTS image_generation_tasks (
  id BIGSERIAL PRIMARY KEY,
  product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
  selected_sku_id VARCHAR(100),
  selected_sku_name TEXT,
  source_image_url TEXT NOT NULL,
  image_role VARCHAR(50) NOT NULL DEFAULT 'secondary',
  template_key VARCHAR(100),
  prompt_text TEXT NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'pending',
  provider VARCHAR(80),
  result_image_url TEXT,
  is_final BOOLEAN DEFAULT FALSE,
  error_message TEXT,
  request_payload JSONB DEFAULT '{}'::jsonb,
  created_at TIMESTAMPTZ DEFAULT NOW(),
  updated_at TIMESTAMPTZ DEFAULT NOW(),
  started_at TIMESTAMPTZ,
  completed_at TIMESTAMPTZ,
  CONSTRAINT image_generation_tasks_status_check CHECK (
    status IN ('pending', 'generating', 'succeeded', 'failed', 'canceled')
  )
);

CREATE INDEX IF NOT EXISTS idx_image_generation_tasks_product_id ON image_generation_tasks(product_id);
CREATE INDEX IF NOT EXISTS idx_image_generation_tasks_status ON image_generation_tasks(status);
