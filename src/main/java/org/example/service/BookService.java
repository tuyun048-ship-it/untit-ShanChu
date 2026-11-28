package org.example.service;
import org.example.Dao.BookDao;
import org.example.Dao.BorrowRecordDao;
import org.example.Dao.impl.BookDaoImpl;
import org.example.Dao.impl.BorrowRecordDaoImpl;
import org.example.entity.Book;
import org.example.entity.Reader;
import org.example.exception.BusinessException;
import org.example.service.impl.BookServiceImpl;
import org.example.util.JdbcUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class BookService implements BookServiceImpl {

    private final BookDaoImpl bookDao=new BookDao();
    private final BorrowRecordDaoImpl borrowDao = new BorrowRecordDao();
    //查询所有图书
    @Override
    public List<Book> getAllBooks(){
        return bookDao.findAll();
    }

    //图书入库
    @Override
    public void addBook(Book book) {
        //判断必要条件
        if (book==null){
            throw new RuntimeException("入库失败：图书信息不能为空！");
        }
        if (book.getBookIsbn()==null || book.getBookIsbn().trim().isEmpty()){
            throw new RuntimeException("入库失败：ISBN 不能为空！");
        }
        if (book.getBookStock() == null || book.getBookStock() < 0) {
            throw new RuntimeException("入库失败：库存数量不能为负数！");
        }
        Book existing=bookDao.findByIsbn(book.getBookIsbn());
        if (existing!=null){
            throw new  RuntimeException("入库失败：该 ISBN (" + book.getBookIsbn() + ") 已存在，请勿重复入库！");
        }

        bookDao.insert(book);
    }

    //修改基础信息
    @Override
    public void updateBookInfo(Book book) {
        if (book == null || book.getBookId() == null) {
            throw new RuntimeException("修改失败：图书ID不能为空！");
        }
        if (book.getBookTitle() == null || book.getBookTitle().trim().isEmpty()) {
            throw new RuntimeException("修改失败：书名不能为空！");
        }
        Book existingBook = bookDao.findById(book.getBookId());
        if (existingBook == null) {
            throw new RuntimeException("修改失败：未找到 ID 为 " + book.getBookId() + " 的图书！");
        }
        if (book.getBookIsbn() != null && !book.getBookIsbn().equals(existingBook.getBookIsbn())) {
            Book isbnCheck = bookDao.findByIsbn(book.getBookIsbn());
            if (isbnCheck != null) {
                throw new RuntimeException("修改失败：新 ISBN 已被其他图书占用！");
            }
        }

        bookDao.update(book);
    }

    //直接调整库存（校验新库存 ≥ 0）
    @Override
    public void updateStock(Integer bookId, int newStock) {
        if (newStock < 0) {
            throw new RuntimeException("调整失败：库存不能为负数！");
        }
        Book book = bookDao.findById(bookId);
        if (book == null) {
            throw new RuntimeException("调整失败：未找到该图书！");
        }
        book.setBookStock(newStock);
        bookDao.update(book);
    }

    //删除图书
    @Override
    public void deleteBook(Integer bookId) {
        if (bookId==null){
            throw new BusinessException("删除失败：图书ID不能为空！");
        }

        // 前置校验：如果有未还记录，禁止删除
        long unreturned = borrowDao.countUnreturnedByBookId(bookId);
        if (unreturned > 0) {
            throw new BusinessException("删除失败：该图书还有未归还记录，禁止删除！");
        }
        bookDao.deleteById(bookId);
    }

    //查详情
    @Override
    public Book getBookById(Integer bookId) {
        if (bookId == null) {
            throw new RuntimeException("查询失败：图书ID不能为空！");
        }
        return bookDao.findById(bookId);
    }

    // ==================== 第二步新增 ====================

    // 分页查询
    @Override
    public List<Book> getBooksByPage(String keyword, String category, int page, int size){

        // 1. 边界校验
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 10;
        }

        // 2. 计算 offset
        int offset = (page - 1) * size;
        // 3. 调用 DAO
        return bookDao.findByPage(keyword, category, offset, size);
    }

    //分页查总数
    @Override
    public long getTotalCount(String keyword, String category) {
        return bookDao.countByCondition(keyword, category);
    }

    // 批量入库
    @Override
    public void batchAddBooks(List<Book> books){
        if (books == null || books.isEmpty()) {
            throw new BusinessException("批量入库失败：图书列表不能为空！");
        }

        // 1. 基础校验
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (book.getBookIsbn() == null || book.getBookIsbn().trim().isEmpty()) {
                throw new BusinessException("批量入库失败：第 " + (i + 1) + " 本书的 ISBN 不能为空！");
            }
            if (book.getBookStock() == null || book.getBookStock() < 0) {
                throw new BusinessException("批量入库失败：第 " + (i + 1) + " 本书的库存不能为负！");
            }
        }

        Connection conn=null;
        try {
            conn=JdbcUtils.getConnection();
            JdbcUtils.beginTransaction(conn);

            // 3. 执行批处理
            bookDao.batchInsert(conn,books);

            // 4. 提交
            JdbcUtils.commit(conn);
        }catch (Exception e){
            JdbcUtils.rollback(conn);
            // 捕获数据库唯一约束异常
            if (e.getCause() instanceof java.sql.SQLException) {
                java.sql.SQLException se = (java.sql.SQLException) e.getCause();
                if ("23000".equals(se.getSQLState())) {
                    throw new BusinessException("批量入库失败：包含已存在的 ISBN，事务已回滚！");
                }
            }
            throw new RuntimeException("批量入库发生系统错误", e);
        } finally {
            JdbcUtils.closeTransaction(conn);
        }

    }


}

