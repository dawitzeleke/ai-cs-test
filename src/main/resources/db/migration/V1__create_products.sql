CREATE TABLE products (
  id BIGSERIAL PRIMARY KEY,
  shop_id TEXT,
  product_id BIGINT NOT NULL,
  title TEXT NOT NULL,
  handle TEXT,
  body_html TEXT,
  variants JSONB,        -- store variants (one product may have many)
  price NUMERIC(12,2),
  created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE UNIQUE INDEX ux_products_product_id ON products(product_id);
