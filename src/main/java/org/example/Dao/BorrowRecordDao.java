package org.example.Dao;

import org.example.Dao.impl.BorrowRecordDaoImpl;
import org.example.entity.BorrowRecord;
import org.example.util.JdbcUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class BorrowRecordDao implements BorrowRecordDaoImpl {
    public BorrowRecordDao() {
        super();
    }

    private BorrowRecord map(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setBorrowId(rs.getInt("borrow_id"));
        record.setBookId(rs.getInt("book_id"));
        record.setReaderId(rs.getInt("reader_id"));
        record.setBorrowDate(rs.getObject("borrow_date", LocalDateTime.class));
        record.setReturnDate(rs.getObject("return_date", LocalDateTime.class)); // 可能为 null
        return record;
    }

    //根据 ID 查记录
    @Override
    public BorrowRecord findById(Integer borrowId) {
        String sql = "SELECT * FROM borrow_record WHERE borrow_id = ?";

        // 自己获取连接，自己关闭
        try (Connection conn = JdbcUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, borrowId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("根据ID查询借阅记录失败，ID: " + borrowId, e);
        }
        return null;
    }

    //插入借阅记录（配合事务）
    @Override
    public void insert(Connection conn, BorrowRecord record) {
        // 借出时 return_date 是空的，所以直接传进去（JDBC 会处理为 NULL）
        String sql= "INSERT INTO borrow_record(book_id, reader_id, borrow_date, return_date) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, record.getBookId());
            ps.setInt(2, record.getReaderId());

            LocalDateTime borrowDate = record.getBorrowDate() != null ? record.getBorrowDate() : LocalDateTime.now();

            ps.setObject(3, borrowDate);
            ps.setObject(4, record.getReturnDate());

            ps.executeUpdate();

        } catch (SQLException e) {
            // 向外抛出，由 Service 层捕获并回滚事务
            throw new RuntimeException("插入借阅记录失败", e);
        }

    }

    //更新归还时间
    @Override
    public int updateReturnDate(Connection conn, Integer borrowId) {
        String sql = "UPDATE borrow_record SET return_date = ? WHERE borrow_id = ? AND return_date IS NULL";

        try (PreparedStatement ps=conn.prepareStatement(sql)){

            ps.setObject(1,LocalDateTime.now());
            ps.setInt(2,borrowId);

            return ps.executeUpdate();
        }catch (SQLException e){
            throw new RuntimeException("更新还书时间失败", e);
        }
    }

    //同人同书校验：查该读者是否借了这本书且未还
    @Override
    public BorrowRecord findUnreturnedByBookAndReader(Integer bookId, Integer readerId){
        String sql="SELECT * FROM borrow_record WHERE book_id = ? AND reader_id = ? AND return_date IS NULL LIMIT 1";

        try (Connection conn = JdbcUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            ps.setInt(2, readerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs); // 复用映射方法
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询读者未还记录失败", e);
        }
        return null;
    }

    //删书前置校验：查某本书有没有未还记录
    @Override
    public long countUnreturnedByBookId(Integer bookId){
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE book_id = ? AND return_date IS NULL";

        try (Connection conn = JdbcUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1); // 获取 COUNT(*) 的结果
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("统计图书未还记录失败", e);
        }
        return 0;
    }

    //删读者前置校验：查某读者有没有未还记录
    @Override
    public long countUnreturnedByReaderId(Integer readerId){
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE reader_id = ? AND return_date IS NULL";

        try (Connection conn = JdbcUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, readerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("统计读者未还记录失败", e);
        }
        return 0;
    }


}
