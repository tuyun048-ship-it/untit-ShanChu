package org.example.Dao.impl;

import org.example.entity.Reader;

import java.util.List;

public interface ReaderDaoImpl {

    //查询全部读者
    List<Reader> findAll();

    //根据 ID 查读者
    Reader findById(Integer readerId);

    //根据电话查读者（电话唯一校验）
    Reader findByPhone(String phone);

    //登记读者
    void insert(Reader reader);

    //修改读者信息
    void update(Reader reader);

    //删除读者
    void deleteById(Integer readerId);
}
