package org.example.service;

import org.example.Dao.BookDao;
import org.example.Dao.BorrowRecordDao;
import org.example.Dao.ReaderDao;
import org.example.Dao.impl.BookDaoImpl;
import org.example.Dao.impl.BorrowRecordDaoImpl;
import org.example.Dao.impl.ReaderDaoImpl;
import org.example.entity.Book;
import org.example.entity.BorrowRecord;
import org.example.entity.Reader;
import org.example.exception.BusinessException;
import org.example.service.impl.BorrowServiceImpl;
import org.example.util.JdbcUtils;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BorrowService implements BorrowServiceImpl {

    private final BookDaoImpl bookDao = new BookDao();
    private final ReaderDaoImpl readerDao = new ReaderDao();
    private final BorrowRecordDaoImpl borrowDao = new BorrowRecordDao();

    // 借书
    @Override
    public void borrowBook(Integer bookId, Integer readerId) {
        // 1. 前置校验（不需要事务，普通查询即可）
        if (bookId == null || readerId ==null){
            throw new BusinessException("借阅失败：图书ID和读者ID不能为空！");
        }
        Reader reader = readerDao.findById(readerId);
        if (reader == null) {
            throw new BusinessException("借阅失败：读者不存在！");
        }
        Book book = bookDao.findById(bookId);
        if (book == null) {
            throw new BusinessException("借阅失败：图书不存在！");
        }
        BorrowRecord existing = borrowDao.findUnreturnedByBookAndReader(bookId, readerId);
        if (existing != null) {
            throw new BusinessException("借阅失败：该读者已借阅此书且未归还！");

        }

        // 2. 开启事务
        Connection conn = null;
        try {
            conn= JdbcUtils.getConnection();
            JdbcUtils.beginTransaction(conn);

            // 3. 核心操作 1：条件扣减库存（防超借）
            int rows=bookDao.decreaseStock(conn,bookId);
            if (rows==0){
                throw new BusinessException("借阅失败：库存不足！");
            }

            // 4. 核心操作 2：插入借阅记录
            BorrowRecord record = new BorrowRecord();
            record.setBookId(bookId);
            record.setReaderId(readerId);
            record.setBorrowDate(LocalDateTime.now());
            record.setReturnDate(null); // 未还
            borrowDao.insert(conn, record);

            // 5. 提交事务
            JdbcUtils.commit(conn);

        }catch (Exception e){
            // 6. 出现任何异常，回滚事务
            JdbcUtils.rollback(conn);
            // 如果是业务异常，直接抛；如果是系统异常，包装一下
            if (e instanceof BusinessException) {
                throw (BusinessException) e;
            }
            throw new RuntimeException("借阅过程中发生系统错误", e);
        }finally {
            // 7. 释放连接，恢复状态
            JdbcUtils.closeTransaction(conn);
        }
    }

    // 还书，返回罚款金额（无罚款返回 0）
    @Override
    public BigDecimal returnBook(Integer borrowId) {
        // 1. 前置校验
        if (borrowId ==null){
            throw new BusinessException("还书失败：借阅记录ID不能为空！");
        }
        BorrowRecord record = borrowDao.findById(borrowId);
        if (record == null) {
            throw new BusinessException("还书失败：借阅记录不存在！");
        }
        if (record.getReturnDate() != null) {
            throw new BusinessException("还书失败：该记录已归还，请勿重复操作！");
        }

        // 2. 开启事务
        Connection conn=null;
        try {
            conn=JdbcUtils.getConnection();
            JdbcUtils.beginTransaction(conn);

            // 3. 核心操作 1：更新归还时间（带 return_date IS NULL 条件防并发）
            int rows=borrowDao.updateReturnDate(conn,borrowId);
            if (rows == 0) {
                throw new BusinessException("还书失败：该记录状态已变更，可能已被归还！");
            }

            // 4. 核心操作 2：增加库存
            bookDao.increaseStock(conn, record.getBookId());

            // 5. 提交事务
            JdbcUtils.commit(conn);

            // 6. 计算罚款（在事务提交后进行，因为即使算错也不应该回滚还书操作）
            return calculateFine(record.getBorrowDate());

        } catch (Exception e){
            JdbcUtils.rollback(conn);
            if (e instanceof BusinessException) {
                throw (BusinessException) e;
            }
            throw new RuntimeException("还书过程中发生系统错误", e);
        }finally {
            JdbcUtils.closeTransaction(conn);
        }
    }

    /**
     * 罚款计算辅助方法
     * 规则：超过 30 天，超出部分每天罚 0.5 元，精确小数
     */
    private BigDecimal calculateFine(LocalDateTime borrowDate) {
        LocalDateTime now = LocalDateTime.now();
        // 计算相差的天数
        long days = ChronoUnit.DAYS.between(borrowDate, now);

        // 如果天数 <= 30，或者数据异常（天数为负），罚款为 0
        if (days <= 30) {
            return BigDecimal.ZERO;
        }

        long overdueDays = days - 30;
        // 罚款 = 超出天数 * 0.5
        return new BigDecimal(overdueDays).multiply(new BigDecimal("0.5"));
    }

    /**
     * 查询所有未归还记录（给借阅列表页用）
     */
    @Override
    public List<BorrowRecord> getUnreturnedRecords() {
        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_record WHERE return_date IS NULL ORDER BY borrow_date DESC";

        try (Connection conn = JdbcUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                BorrowRecord record = new BorrowRecord();
                record.setBorrowId(rs.getInt("borrow_id"));
                record.setBookId(rs.getInt("book_id"));
                record.setReaderId(rs.getInt("reader_id"));
                record.setBorrowDate(rs.getObject("borrow_date", LocalDateTime.class));
                record.setReturnDate(rs.getObject("return_date", LocalDateTime.class));
                list.add(record);
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询未归还记录失败", e);
        }
        return list;
    }
}
