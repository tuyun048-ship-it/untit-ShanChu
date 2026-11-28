package org.example.entity;

import java.time.LocalDateTime;

public class Reader {
    private Integer readerId;
    private String readerName;
    private String readerPhone;
    private LocalDateTime regDate;

    public Reader(){}

    public Reader(Integer readerId, String readerName, String readerPhone, LocalDateTime regDate) {
        this.readerId = readerId;
        this.readerName = readerName;
        this.readerPhone = readerPhone;
        this.regDate = regDate;
    }

    @Override
    public String toString() {
        return "Reader{" +
                "readerId=" + readerId +              // ← 修正标签
                ", readerName='" + readerName + '\'' +
                ", readerPhone='" + readerPhone + '\'' +
                ", regDate=" + regDate +              // ← 修正标签
                '}';
    }

    public Integer getReaderId() {
        return readerId;
    }

    public void setReaderId(Integer readerId) {
        this.readerId = readerId;
    }

    public String getReaderName() {
        return readerName;
    }

    public void setReaderName(String readerName) {
        this.readerName = readerName;
    }

    public String getReaderPhone() {
        return readerPhone;
    }

    public void setReaderPhone(String readerPhone) {
        this.readerPhone = readerPhone;
    }

    public LocalDateTime getRegDate() {
        return regDate;
    }

    public void setRegDate(LocalDateTime regDate) {
        this.regDate = regDate;
    }
}