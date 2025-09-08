CREATE TABLE suppliers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    address TEXT,
    enterprise_id BIGINT NOT NULL,
    CONSTRAINT fk_supplier_enterprise
        FOREIGN KEY (enterprise_id)
            REFERENCES enterprises (id)
);