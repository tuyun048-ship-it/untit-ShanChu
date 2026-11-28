package org.example.service.impl;

import org.example.entity.Book;
import org.example.entity.BorrowRecord;

import java.math.BigDecimal;
import java.util.List;

public interface BorrowServiceImpl {
    // 借书
    void borrowBook(Integer bookId, Integer readerId);

    // 还书，返回罚款金额（无罚款返回 0）
    BigDecimal returnBook(Integer borrowId);

    List<BorrowRecord> getUnreturnedRecords();
}
