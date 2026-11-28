package org.example.service.impl;

import org.example.entity.Reader;

import java.util.List;

public interface ReaderServiceImpl {

    //读者登记
    void registerReader(Reader reader);

    //修改读者信息
    void updateReaderInfo(Reader reader);

    //删除读者
    void deleteReader(Integer readerId);

    //查询读者详情（按 ID）
    Reader getReaderById(Integer readerId);

    //查询读者（按电话）
    Reader getReaderByPhone(String phone);

    //查询所有读者（第一步验证用）
    List<Reader> getAllReaders();
}
