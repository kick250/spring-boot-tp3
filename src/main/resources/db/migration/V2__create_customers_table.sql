CREATE TABLE customers (
   id BIGINT AUTO_INCREMENT PRIMARY KEY,
   full_name VARCHAR(255) NOT NULL,
   email VARCHAR(255) NOT NULL,
   enterprise_id BIGINT NOT NULL,
   CONSTRAINT fk_customer_enterprise
       FOREIGN KEY (enterprise_id)
           REFERENCES enterprises (id)
);
