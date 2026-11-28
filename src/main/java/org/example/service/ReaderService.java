package org.example.service;

import org.example.Dao.BorrowRecordDao;
import org.example.Dao.ReaderDao;
import org.example.Dao.impl.BorrowRecordDaoImpl;
import org.example.Dao.impl.ReaderDaoImpl;
import org.example.entity.Reader;
import org.example.exception.BusinessException;
import org.example.service.impl.ReaderServiceImpl;

import java.util.List;

public class ReaderService implements ReaderServiceImpl {

    private final ReaderDaoImpl readerDao = new ReaderDao();
    private final BorrowRecordDaoImpl borrowDao = new BorrowRecordDao();


    //读者登记
    @Override
    public void registerReader(Reader reader) {
        if (reader==null){
            throw new RuntimeException("登记失败：读者信息不能为空！");
        }
        if (reader.getReaderName() == null || reader.getReaderName().trim().isEmpty()) {
            throw new RuntimeException("登记失败：姓名不能为空！");
        }
        if (reader.getReaderPhone() != null && !reader.getReaderPhone().trim().isEmpty()) {
            Reader existing = readerDao.findByPhone(reader.getReaderPhone());
            if (existing != null) {
                throw new RuntimeException("登记失败：该电话号码已被注册！");
            }
        }
        readerDao.insert(reader);

    }

    //修改读者信息
    @Override
    public void updateReaderInfo(Reader reader) {
        if (reader==null || reader.getReaderId()==null){
            throw new RuntimeException("修改失败：读者ID不能为空！");
        }
        if (reader.getReaderName()==null || reader.getReaderName().trim().isEmpty()){
            throw new RuntimeException("修改失败：姓名不能为空！");
        }
        Reader existId=readerDao.findById(reader.getReaderId());
        if (existId==null){
            throw new RuntimeException("修改失败：未找到 ID 为 " + reader.getReaderId() + " 的读者！");
        }
        if (reader.getReaderPhone() != null
                && !reader.getReaderPhone().equals(existId.getReaderPhone())) {
            Reader phoneCheck = readerDao.findByPhone(reader.getReaderPhone());
            if (phoneCheck != null) {
                throw new RuntimeException("修改失败：该电话号码已被其他读者使用！");
            }
        }
        readerDao.update(reader);
    }

    //删除读者
    @Override
    public void deleteReader(Integer readerId) {
        if (readerId == null) {
            throw new RuntimeException("删除失败：读者ID不能为空！");
        }
        // 前置校验：有未还记录禁止删除
        long unreturned = borrowDao.countUnreturnedByReaderId(readerId);
        if (unreturned > 0) {
            throw new BusinessException("删除失败：该读者还有未归还记录，禁止删除！");
        }
        readerDao.deleteById(readerId);
    }

    //查询读者详情（按 ID）
    @Override
    public Reader getReaderById(Integer readerId) {
        if (readerId == null) {
            throw new RuntimeException("查询失败：读者ID不能为空！");
        }
        return readerDao.findById(readerId);
    }

    //查询读者（按电话）
    @Override
    public Reader getReaderByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new RuntimeException("查询失败：电话不能为空！");
        }
        return readerDao.findByPhone(phone);
    }

    //查询所有读者（第一步验证用）
    @Override
    public List<Reader> getAllReaders() {
        return readerDao.findAll();
    }
}
