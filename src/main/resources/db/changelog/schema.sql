--liquibase formatted sql
--changeset spacecats:1
CREATE SEQUENCE order_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE category (id varchar(255) PRIMARY KEY, name varchar(255) NOT NULL, description text NOT NULL);
CREATE TABLE product (id varchar(255) PRIMARY KEY, name varchar(255) NOT NULL, description text NOT NULL,
    price numeric(19,2) NOT NULL CHECK (price > 0), category_id varchar(255) NOT NULL REFERENCES category(id),
    seller_email varchar(255) NOT NULL, stock_quantity integer NOT NULL CHECK (stock_quantity >= 0));
CREATE TABLE market_order (id bigint PRIMARY KEY, order_number uuid NOT NULL, customer_email varchar(255) NOT NULL, created_at timestamp with time zone NOT NULL);
CREATE TABLE order_line (order_id bigint REFERENCES market_order(id), line_no integer NOT NULL,
    product_id varchar(255) NOT NULL REFERENCES product(id), quantity integer NOT NULL CHECK (quantity > 0),
    unit_price numeric(19,2) NOT NULL CHECK (unit_price > 0), PRIMARY KEY(order_id,line_no));
CREATE TABLE order_cat (order_id bigint REFERENCES market_order(id), position integer NOT NULL,
    cat_name varchar(255) NOT NULL, PRIMARY KEY(order_id, position));
--changeset spacecats:2
ALTER TABLE product ADD CONSTRAINT uq_product_category_name UNIQUE(category_id,name);
ALTER TABLE market_order ADD CONSTRAINT uq_order_number UNIQUE(order_number);
CREATE INDEX ix_product_name ON product(name);
CREATE INDEX ix_order_line_product ON order_line(product_id);
--changeset spacecats:3
INSERT INTO category VALUES ('cat-toys','Toys','Space toys'), ('cat-food','Food','Cat food'), ('cat-furniture','Furniture','Orbital furniture');
INSERT INTO product VALUES
('prd-star-yarn','Star Antigravity Yarn','Self-floating yarn ball for zero-gravity cat lounges.',29.99,'cat-toys','vendor@cosmo-cats.market',42),
('prd-galaxy-milk','Galaxy Milk','Lactose-free cosmic milk enriched with meteor minerals.',12.50,'cat-food','milkbar@cosmo-cats.market',128),
('prd-comet-scratcher','Comet Scratcher','Durable asteroid-fiber scratching post for interstellar claws.',84.00,'cat-furniture','scratchers@cosmo-cats.market',9);
