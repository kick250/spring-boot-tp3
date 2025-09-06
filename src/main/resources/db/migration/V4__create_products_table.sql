CREATE TABLE products (
      id BIGINT AUTO_INCREMENT PRIMARY KEY,
      name VARCHAR(255) NOT NULL,
      price DOUBLE PRECISION NOT NULL,
      enterprise_id BIGINT NOT NULL,
      CONSTRAINT fk_product_enterprise
          FOREIGN KEY (enterprise_id)
              REFERENCES enterprises (id)
);
