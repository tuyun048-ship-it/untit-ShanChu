package org.example.Dao;

import org.example.Dao.impl.ReaderDaoImpl;
import org.example.entity.Reader;
import org.example.util.JdbcUtils;

import javax.xml.transform.Result;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReaderDao implements ReaderDaoImpl {

    private Reader map(ResultSet rs)throws SQLException{
        Reader reader =new Reader();
        reader.setReaderId(rs.getInt("reader_id"));
        reader.setReaderName(rs.getString("reader_name"));
        reader.setReaderPhone(rs.getString("reader_phone"));
        // 处理 LocalDateTime 类型的时间读取
        reader.setRegDate(rs.getObject("reg_date", LocalDateTime.class));
        return reader;
    }

    //查询全部读者
    @Override
    public List<Reader> findAll(){
        List<Reader> list=new ArrayList<>();
        String sql= "SELECT * FROM reader";

        try (Connection conn=JdbcUtils.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql);
             ResultSet rs=ps.executeQuery();){

            while (rs.next()){
                list.add(map(rs));
            }

        }catch (SQLException e){
            throw new RuntimeException("查询所有读者失败", e);
        }
        return list;
    }

    //根据 ID 查读者
    @Override
    public Reader findById(Integer readerId) {
        String sql="SELECT * FROM reader WHERE reader_id = ?";

        try (Connection conn= JdbcUtils.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)){
            // 1. 必须先设置参数
             ps.setInt(1, readerId);

             // 2. 然后执行查询并处理结果（需要再套一层 try-with-resources 来管理 ResultSet）
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }catch (SQLException e){
            throw new RuntimeException("根据ID查询读者失败，ID: " + readerId, e);
        }
        return null;
    }

    //根据电话查读者（电话唯一校验）
    @Override
    public Reader findByPhone(String phone) {
        String sql="SELECT * FROM reader WHERE reader_phone = ?";

        try (Connection conn=JdbcUtils.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)){
            ps.setString(1,phone);
            try (ResultSet rs=ps.executeQuery()){
                if (rs.next()){
                    return map(rs);
                }
            }
        }catch (SQLException e){
            throw new RuntimeException("根据电话查询读者失败，电话: " + phone, e);

        }
        return null;
    }

    //登记读者
    @Override
    public void insert(Reader reader) {
        String sql="INSERT INTO reader(reader_name, reader_phone, reg_date) VALUES (?, ?, ?)";

        try (Connection conn=JdbcUtils.getConnection();
        PreparedStatement ps=conn.prepareStatement(sql)){

            ps.setString(1,reader.getReaderName());
            ps.setString(2,reader.getReaderPhone());

            LocalDateTime regDate=reader.getRegDate() != null
                    ? reader.getRegDate() : LocalDateTime.now();

            ps.setObject(3,regDate);
            ps.executeUpdate();
        }catch (SQLException e){
            if ("23000".equals(e.getSQLState())) {
                throw new RuntimeException("登记失败：该电话号码已被注册！", e);
            }
            throw new RuntimeException("登记读者失败", e);
        }
    }

    //修改读者信息
    @Override
    public void update(Reader reader) {
        String sql="UPDATE reader SET reader_name = ?, reader_phone = ? WHERE reader_id = ?";

        try (Connection conn=JdbcUtils.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)){

            ps.setString(1,reader.getReaderName());
            ps.setString(2, reader.getReaderPhone());
            ps.setInt(3, reader.getReaderId());

            int rows=ps.executeUpdate();
            if (rows==0){
                throw new RuntimeException("修改失败：未找到 ID 为 " + reader.getReaderId() + " 的读者");
            }
        }catch (SQLException e){
            if ("23000".equals(e.getSQLState())) {
                throw new RuntimeException("修改失败：该电话号码已被其他读者使用！", e);
            }
            throw new RuntimeException("修改读者信息失败", e);
        }
    }

    //删除读者
    @Override
    public void deleteById(Integer readerId) {
        String sql = "DELETE FROM reader WHERE reader_id = ?";

        try (Connection conn = JdbcUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, readerId);

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new RuntimeException("删除失败：未找到 ID 为 " + readerId + " 的读者");
            }

        } catch (SQLException e) {
            // 业务规则：如果有未还书记录，数据库外键会拦截删除
            if ("23000".equals(e.getSQLState())) {
                throw new RuntimeException("删除失败：该读者有未归还的借阅记录，禁止删除！", e);
            }
            throw new RuntimeException("删除读者失败", e);
        }
    }
}
