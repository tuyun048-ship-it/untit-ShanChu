CREATE DATABASE IF NOT EXISTS library
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE library;
-- 2. 图书表
DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS book;

CREATE TABLE book (
                      book_id        INT           NOT NULL AUTO_INCREMENT COMMENT '图书ID',
                      book_isbn      VARCHAR(32)   NOT NULL                COMMENT 'ISBN，唯一',
                      book_title     VARCHAR(200)  NOT NULL                COMMENT '书名',
                      book_author    VARCHAR(100)  DEFAULT NULL            COMMENT '作者',
                      book_price     DECIMAL(10,2) DEFAULT NULL            COMMENT '价格，精确小数',
                      book_stock     INT           NOT NULL DEFAULT 0      COMMENT '当前可借库存',
                      book_category  VARCHAR(50)   DEFAULT NULL            COMMENT '分类',
                      PRIMARY KEY (book_id),
                      UNIQUE KEY uk_book_isbn (book_isbn),
                      CONSTRAINT ck_book_stock CHECK (book_stock >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书';

-- 3. 读者表
DROP TABLE IF EXISTS reader;

CREATE TABLE reader (
                        reader_id      INT           NOT NULL AUTO_INCREMENT COMMENT '读者ID',
                        reader_name    VARCHAR(50)   NOT NULL                COMMENT '姓名',
                        reader_phone   VARCHAR(20)   DEFAULT NULL            COMMENT '电话，唯一，可空',
                        reg_date       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                        PRIMARY KEY (reader_id),
                        UNIQUE KEY uk_reader_phone (reader_phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='读者';

-- 4. 借阅记录表
CREATE TABLE borrow_record (
                               borrow_id      INT           NOT NULL AUTO_INCREMENT COMMENT '借阅记录ID',
                               book_id        INT           NOT NULL                COMMENT '图书ID',
                               reader_id      INT           NOT NULL                COMMENT '读者ID',
                               borrow_date    DATETIME      NOT NULL                COMMENT '借出时间',
                               return_date    DATETIME      DEFAULT NULL            COMMENT '归还时间，NULL=未还',
                               PRIMARY KEY (borrow_id),
                               KEY idx_br_book (book_id),
                               KEY idx_br_reader (reader_id),
                               KEY idx_br_return (return_date),
                               CONSTRAINT fk_br_book   FOREIGN KEY (book_id)   REFERENCES book (book_id)   ON DELETE RESTRICT ON UPDATE CASCADE,
                               CONSTRAINT fk_br_reader FOREIGN KEY (reader_id) REFERENCES reader (reader_id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅记录';