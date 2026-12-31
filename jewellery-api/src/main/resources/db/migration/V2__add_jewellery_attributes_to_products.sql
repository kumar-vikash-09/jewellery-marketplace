
ALTER TABLE products
ADD COLUMN metal_type VARCHAR(30),
ADD COLUMN purity VARCHAR(30),
ADD COLUMN gross_weight_grams NUMERIC(10,3),
ADD COLUMN making_charges NUMERIC(12,2);
