package org.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.entity.Book;
import org.example.exception.BusinessException;
import org.example.service.BookService;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/book/add")
public class BookAddServlet extends HttpServlet {

    private final BookService bookService=new BookService();

    // 访问新增页面（GET 请求）
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 直接跳转到填写表单的 JSP 页面
        req.getRequestDispatcher("/WEB-INF/book_add.jsp").forward(req,resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        try {
            // 1. 接收表单数据
            String isbn = req.getParameter("isbn");
            String title = req.getParameter("title");
            String author = req.getParameter("author");
            String priceStr = req.getParameter("price");
            String stockStr = req.getParameter("stock");
            String category = req.getParameter("category");

            // 2. 数据类型转换
            BigDecimal price=new BigDecimal(priceStr);
            int stock=Integer.parseInt(stockStr);

            // 3. 封装实体并调用 Service
            Book book = new Book(null, isbn, title, author, price, stock, category);
            bookService.addBook(book);

            // 4. 成功：使用重定向跳转到列表页（防止用户刷新重复提交表单）
            resp.sendRedirect(req.getContextPath() + "/book/list");
        }catch (BusinessException e){
            // 5. 失败：捕获自定义业务异常（比如 ISBN 重复），把错误信息传回前端
            req.setAttribute("errorMsg",e.getMessage());
            req.getRequestDispatcher("/WEB-INF/book_add.jsp").forward(req, resp);
        }catch (Exception e){
            // 其他系统异常
            req.setAttribute("errorMsg", "系统异常：" + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/book_add.jsp").forward(req, resp);
        }
    }
}
