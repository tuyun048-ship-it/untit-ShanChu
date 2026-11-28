package org.example.Dao.impl;

import org.example.entity.BorrowRecord;

import java.sql.Connection;

public interface BorrowRecordDaoImpl {

    //根据 ID 查记录
    BorrowRecord findById(Integer borrowId);

    //插入借阅记录（配合事务）
    void insert(Connection conn, BorrowRecord record);

    //更新归还时间
    int updateReturnDate(Connection conn, Integer borrowId);

    //同人同书校验：查该读者是否借了这本书且未还
    BorrowRecord findUnreturnedByBookAndReader(Integer bookId, Integer readerId);

    //删书前置校验：查某本书有没有未还记录
    long countUnreturnedByBookId(Integer bookId);

    //删读者前置校验：查某读者有没有未还记录
    long countUnreturnedByReaderId(Integer readerId);



}
