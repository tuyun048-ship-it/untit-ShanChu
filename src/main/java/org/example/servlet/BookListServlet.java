package org.example.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.entity.Book;
import org.example.service.BookService;

import java.io.IOException;
import java.util.List;

// 访问路径：http://localhost:8080/book/list
@WebServlet("/book/list")
public class BookListServlet extends HttpServlet {

    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        String keyword=req.getParameter("keyword");
        String category=req.getParameter("category");
        String pageStr=req.getParameter("page");

        // ========= 1. 解析页码，防非法参数 =========
        int page=1;
        if (pageStr !=null && !pageStr.trim().isEmpty()){
            page=Integer.parseInt(pageStr);
        }
        int size=5;

        List<Book> bookList=bookService.getBooksByPage(keyword, category, page, size);

        req.setAttribute("books",bookList);
        req.setAttribute("currentPage",page);
        req.setAttribute("keyword",keyword);
        req.setAttribute("category", category);

        req.getRequestDispatcher("/WEB-INF/book_list.jsp").forward(req, resp);
    }



}











