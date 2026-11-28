package org.example.Dao.impl;

import org.example.entity.Book;

import java.sql.Connection;
import java.util.List;

public interface BookDaoImpl {

    //根据 ID 查图书
    Book findById(Integer boolId);

    //根据 ISBN 查图书
    Book findByIsbn(String isbn);

    //查所有图书
    List<Book> findAll();

    //新增图书
    void insert(Book book);

    //更新图书信息（书名、作者等，不含库存）
    void  update(Book book);

    //删除图书
    void deleteById(Integer bookId);

    //跟新库存
    void updateStock(Integer bookId, int newStock);

    // 分页 + 模糊查询（keyword 匹配书名/作者，category 精确匹配）
    List<Book> findByPage(String keyword, String category, int offset, int limit);

    // 配合分页查总数
    long countByCondition(String keyword, String category);

    // 借书专用：条件扣减库存（配合事务）
    int decreaseStock(Connection conn, Integer bookId);

    //  还书专用：增加库存（配合事务）
    int increaseStock(Connection conn, Integer bookId);

    //  批量插入（配合批处理，注意传入 Connection）
    void batchInsert(Connection conn, List<Book> books);

}
