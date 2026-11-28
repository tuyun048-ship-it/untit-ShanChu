USE library;

-- ==========================================
-- 存储过程/触发器脚本 (当前阶段留空)
-- ==========================================

-- 示例：以后可以写一个借书的存储过程
DELIMITER //
CREATE PROCEDURE borrow_book_proc(IN p_book_id INT, IN p_reader_id INT)
    BEGIN
    -- 开启事务
    START TRANSACTION;
    -- 扣减库存
    UPDATE book SET book_stock = book_stock - 1 WHERE book_id = p_book_id AND book_stock > 0;
    -- 插入借阅记录
    INSERT INTO borrow_record(book_id, reader_id, borrow_date) VALUES (p_book_id, p_reader_id, NOW());
    COMMIT;
    END //
DELIMITER ;