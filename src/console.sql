-- database_product_management.sql
CREATE DATABASE productmanagement;

\c productmanagement

CREATE TABLE product (
                         product_id SERIAL PRIMARY KEY,
                         product_name VARCHAR(100) NOT NULL UNIQUE,
                         product_price FLOAT NOT NULL CHECK (product_price > 0),
                         product_title VARCHAR(200) NOT NULL,
                         product_created DATE NOT NULL,
                         product_catalog VARCHAR(100) NOT NULL,
                         product_status BIT DEFAULT B'1'
);

-- Lấy tất cả sản phẩm
CREATE OR REPLACE FUNCTION get_all_products()
    RETURNS SETOF product
    LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY SELECT * FROM product ORDER BY product_id;
END;
$$;

-- Kiểm tra tồn tại danh mục
CREATE OR REPLACE FUNCTION check_catalog_exists(p_catalog VARCHAR)
    RETURNS BOOLEAN
    LANGUAGE plpgsql AS $$
DECLARE cnt INT;
BEGIN
    SELECT COUNT(*) INTO cnt FROM product WHERE product_catalog = p_catalog;
    RETURN cnt > 0;
END;
$$;

-- Thêm sản phẩm
CREATE OR REPLACE PROCEDURE add_product(
    p_name VARCHAR, p_price FLOAT, p_title VARCHAR,
    p_created DATE, p_catalog VARCHAR
)
    LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO product(product_name, product_price, product_title, product_created, product_catalog)
    VALUES (p_name, p_price, p_title, p_created, p_catalog);
END;
$$;

-- Cập nhật sản phẩm
CREATE OR REPLACE PROCEDURE update_product(
    p_id INT, p_name VARCHAR, p_price FLOAT, p_title VARCHAR,
    p_created DATE, p_catalog VARCHAR
)
    LANGUAGE plpgsql AS $$
BEGIN
    UPDATE product SET product_name = p_name, product_price = p_price,
                       product_title = p_title, product_created = p_created, product_catalog = p_catalog
    WHERE product_id = p_id;
END;
$$;

-- Xóa sản phẩm
CREATE OR REPLACE PROCEDURE delete_product(p_id INT)
    LANGUAGE plpgsql AS $$
BEGIN
    DELETE FROM product WHERE product_id = p_id;
END;
$$;

-- Lấy sản phẩm theo mã
CREATE OR REPLACE FUNCTION get_product_by_id(p_id INT)
    RETURNS SETOF product
    LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY SELECT * FROM product WHERE product_id = p_id;
END;
$$;

-- Tìm kiếm theo tên (tương đối)
CREATE OR REPLACE FUNCTION search_product_by_name(p_name VARCHAR)
    RETURNS SETOF product
    LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY SELECT * FROM product WHERE product_name ILIKE '%' || p_name || '%';
END;
$$;

-- Thống kê theo danh mục
CREATE OR REPLACE FUNCTION count_product_by_catalog()
    RETURNS TABLE(catalog VARCHAR, so_luong BIGINT)
    LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY SELECT product_catalog, COUNT(*) FROM product GROUP BY product_catalog;
END;
$$;