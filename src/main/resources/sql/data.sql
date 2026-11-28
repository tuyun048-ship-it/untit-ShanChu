USE library;

-- 1. 清空数据（顺序不能变：先子后父）
DELETE FROM borrow_record;
DELETE FROM reader;
DELETE FROM book;

-- 2. 重置自增 ID 为 1（让每次测试打印出来的 ID 都是 1, 2, 3...）
ALTER TABLE borrow_record AUTO_INCREMENT = 1;
ALTER TABLE reader        AUTO_INCREMENT = 1;
ALTER TABLE book          AUTO_INCREMENT = 1;

-- 3. （可选）如果你想手动塞两本书测试，就把下面两行的注释取消掉
INSERT INTO book (book_isbn, book_title, book_author, book_price, book_stock, book_category)
VALUES
    ('978-7-111-00001-1', 'Java核心技术 卷I', 'Cay S. Horstmann', 149.00, 10, '计算机'),
    ('978-7-115-00002-2', '算法导论', 'Thomas H. Cormen', 128.00, 5, '计算机'),
    ('978-7-536-00003-3', '三体（全集）', '刘慈欣', 68.00, 20, '科幻小说'),
    ('978-7-506-00004-4', '活着', '余华', 45.00, 8, '当代文学'),
    ('978-7-111-00005-5', '深入理解计算机系统', 'Randal E. Bryant', 139.00, 3, '计算机');

-- 4. （可选）手动塞两个读者
INSERT INTO reader (reader_name, reader_phone)
VALUES ('测试读者1', '13900000001'),
       ('张三', '13800000001'),
       ('李四', '13800000002'),
       ('王五', '13800000003'),
       ('赵六', '13800000004'),
       ('钱七', '13800000005');
