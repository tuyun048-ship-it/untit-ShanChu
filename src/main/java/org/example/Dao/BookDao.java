package org.example.Dao;

import org.example.Dao.impl.BookDaoImpl;
import org.example.entity.Book;
import org.example.util.JdbcUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDao implements BookDaoImpl {

    private Book map(ResultSet rs)throws SQLException{
        Book book = new Book();
        book.setBookId(rs.getInt("book_id"));
        book.setBookIsbn(rs.getString("book_isbn"));
        book.setBookTitle(rs.getString("book_title"));
        book.setBookAuthor(rs.getString("book_author"));
        book.setBookPrice(rs.getBigDecimal("book_price"));
        book.setBookStock(rs.getInt("book_stock"));
        book.setBookCategory(rs.getString("book_category"));
        return book;
    }

    //根据 ID 查图书
    @Override
    public Book findById(Integer bookId){
        String sql="SELECT * FROM book WHERE book_id=?";
        try (Connection conn= JdbcUtils.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)){

            ps.setInt(1,bookId);

            try (ResultSet rs=ps.executeQuery()){
                if (rs.next()){
                    return map(rs);
                }
            }
        }catch (SQLException e){
            throw  new RuntimeException("根据ID查询图书失败，ID: " + bookId, e);
        }
        return null;
    }


    //根据 ISBN 查图书
    @Override
    public Book findByIsbn(String isbn){
        String sql="SELECT * FROM book WHERE book_isbn=?";
        try (Connection conn=JdbcUtils.getConnection();
             PreparedStatement pre=conn.prepareStatement(sql)){
            pre.setString(1,isbn);
            try (ResultSet rs=pre.executeQuery()){
                if (rs.next()){

                    return map(rs);
                }
            }

        }catch (SQLException e){
            throw new RuntimeException("根据isbn查询图书失败，isbn: " + isbn, e);
        }
        return null;
    }

    //查所有图书
    @Override
    public List<Book> findAll(){
        List<Book>list=new ArrayList<>();
        String sql="SELECT * FROM book";

        try (Connection conn=JdbcUtils.getConnection();
             PreparedStatement pre = conn.prepareStatement(sql);
             ResultSet rs=pre.executeQuery()){
            while (rs.next()){
                list.add(map(rs));
            }
        }catch (SQLException e){
            throw new RuntimeException("查询所有图书失败", e);
        }
        return list;
    }

    //新增图书
    @Override
    public void insert(Book book){
        String sql="INSERT INTO book(book_isbn, book_title, book_author, book_price, book_stock, book_category) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn=JdbcUtils.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)){

            ps.setString(1,book.getBookIsbn());
            ps.setString(2, book.getBookTitle());
            ps.setString(3, book.getBookAuthor());
            ps.setBigDecimal(4, book.getBookPrice());
            ps.setInt(5, book.getBookStock());
            ps.setString(6, book.getBookCategory());

            int rows= ps.executeUpdate();

            if (rows > 0) {
                System.out.println("图书入库成功！");
            }
        }catch (SQLException e){
            if ("23000".equals(e.getSQLState())) {
                throw new RuntimeException("入库失败：该 ISBN 已存在！", e);
            }
            throw new RuntimeException("图书入库失败", e);
        }
    }

    //更新图书信息（书名、作者等，不含库存）
    @Override
    public void update(Book book){
        String sql="UPDATE book SET book_title=?, book_author=?, book_price=?, book_category=? WHERE book_id=?";
        try (Connection conn=JdbcUtils.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)){

            ps.setString(1, book.getBookTitle());
            ps.setString(2, book.getBookAuthor());
            ps.setBigDecimal(3, book.getBookPrice());
            ps.setString(4, book.getBookCategory());
            ps.setInt(5, book.getBookId());

            int row= ps.executeUpdate();
            if (row==0){
                throw new RuntimeException("更新失败：未找到 ID 为 " + book.getBookId() + " 的图书");
            }

        }catch (SQLException e){
            throw new RuntimeException("更新图书失败", e);
        }
    }

    //删除图书
    @Override
    public void deleteById(Integer bookId){
        String sql="DELETE FROM book WHERE book_id = ?";

        try (Connection conn=JdbcUtils.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)){

            ps.setInt(1, bookId);

            int rows = ps.executeUpdate();
            if (rows == 0) {
                // 说明这个 ID 不存在，没删掉任何东西
                throw new RuntimeException("删除失败：未找到 ID 为 " + bookId + " 的图书");
            }
        }catch (SQLException e){
            if ("23000".equals(e.getSQLState())) {
                throw new RuntimeException("删除失败：该书有借阅历史记录，禁止删除！", e);
            }
            throw new RuntimeException("删除图书失败", e);
        }
    }

    //跟新库存
    @Override
    public void updateStock(Integer bookId, int newStock) {
        String sql = "UPDATE book SET book_stock=? WHERE book_id=?";

        try (Connection conn=JdbcUtils.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)){

            ps.setInt(1,newStock);
            ps.setInt(2,bookId);

            int row=ps.executeUpdate();

            if (row==0){
                throw new RuntimeException("未找到 ID 为 " + bookId + " 的图书");
            }

        }catch (SQLException e){
            throw new RuntimeException("更新图书库存失败，bookId=" + bookId, e);
        }
    }

    //分页 + 模糊查询（keyword 匹配书名/作者，category 精确匹配）
    @Override
    public List<Book> findByPage(String keyword, String category, int offset, int limit){
        List<Book> list=new ArrayList<>();

        StringBuilder sql=new StringBuilder("SELECT * FROM book WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword!=null && !keyword.trim().isEmpty()){
            sql.append("AND (book_title LIKE ? OR book_author LIKE ?) ");
            String likeKeyword = "%" + keyword.trim() + "%";
            params.add(likeKeyword);
            params.add(likeKeyword);
        }
        if (category!=null && !category.trim().isEmpty()){
            sql.append("AND book_category = ? ");
            params.add(category.trim());
        }

        sql.append("LIMIT ?, ?");
        params.add(offset);
        params.add(limit);

        try (Connection conn=JdbcUtils.getConnection();
        PreparedStatement ps=conn.prepareStatement(sql.toString())){

            for (int i=0;i<params.size();i++){
                ps.setObject(i+1,params.get(i));
            }

            try(ResultSet rs=ps.executeQuery()) {
                while (rs.next()){
                    list.add(map(rs));
                }
            }
        }catch (SQLException e){
            throw new RuntimeException("分页查询图书失败", e);
        }
        return list;
    }

    //配合分页查总数
    @Override
    public long countByCondition(String keyword,String category){
        StringBuilder sql=new StringBuilder("SELECT COUNT(*) FROM book WHERE 1=1");
        List<Object> params=new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (book_title LIKE ? OR book_author LIKE ?) ");
            String likeKeyword = "%" + keyword.trim() + "%";
            params.add(likeKeyword);
            params.add(likeKeyword);
        }
        if (category != null && !category.trim().isEmpty()) {
            sql.append("AND book_category = ? ");
            params.add(category.trim());
        }

        try (Connection conn=JdbcUtils.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql.toString())){

            for (int i=0;i<params.size();i++){
                ps.setObject(i+1,params.get(i));
            }

            try (ResultSet rs=ps.executeQuery()){
                if (rs.next()){
                    return rs.getLong(1);
                }
            }

        }catch (SQLException e){
            throw new RuntimeException("统计图书数量失败", e);
        }
        return 0;
    }

    //借书专用：条件扣减库存（配合事务）
    // SQL: UPDATE book SET book_stock = book_stock - 1 WHERE book_id = ? AND book_stock > 0
    // 返回受影响行数（1=成功，0=库存不足或书不存在）
    @Override
    public int decreaseStock(Connection conn, Integer bookId){
        String sql="UPDATE book SET book_stock = book_stock - 1 WHERE book_id = ? AND book_stock > 0";

        try (PreparedStatement ps=conn.prepareStatement(sql)){
            ps.setInt(1,bookId);
            return ps.executeUpdate();
        }catch (SQLException e){
            throw new RuntimeException("增加库存失败", e);
        }
    }

    // 4. 还书专用：增加库存（配合事务）
    // SQL: UPDATE book SET book_stock = book_stock + 1 WHERE book_id = ?
    @Override
    public int increaseStock(Connection conn, Integer bookId){
        String sql = "UPDATE book SET book_stock = book_stock + 1 WHERE book_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("增加库存失败", e);
        }
    }

    // 5. 批量插入（配合批处理，注意传入 Connection）
    @Override
    public void batchInsert(Connection conn, List<Book> books){
        if (books == null || books.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO book(book_isbn, book_title, book_author, book_price, book_stock, book_category) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            for (Book book : books) {
                ps.setString(1, book.getBookIsbn());
                ps.setString(2, book.getBookTitle());
                ps.setString(3, book.getBookAuthor());
                ps.setBigDecimal(4, book.getBookPrice());
                ps.setInt(5, book.getBookStock());
                ps.setString(6, book.getBookCategory());
                ps.addBatch(); // 添加到批次
            }

            ps.executeBatch();

        } catch (SQLException e) {
            throw new RuntimeException("批量插入图书失败", e);
        }
    }



}
