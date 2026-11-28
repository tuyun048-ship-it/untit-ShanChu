package org.example.service.impl;

import org.example.entity.Book;

import java.util.List;

public interface BookServiceImpl {

    //查询所有图书
    List<Book> getAllBooks();

    //图书入库
    void addBook(Book book);

    //修改基础信息
    void updateBookInfo(Book book);

    //直接调整库存（校验新库存 ≥ 0）
    void updateStock(Integer bookId, int newStock);

    //删除图书
    void deleteBook(Integer bookId);

    //查详情
    Book getBookById(Integer bookId);

// ==================== 第二步新增 ====================

    // 分页查询
    List<Book> getBooksByPage(String keyword, String category, int page, int size);

    //配合分页查总条数
    long getTotalCount(String keyword, String category);

    // 批量入库
    void batchAddBooks(List<Book> books);

}
