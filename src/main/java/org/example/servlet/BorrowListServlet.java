package org.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.service.BorrowService;

import java.io.IOException;

/**
 * 借阅记录列表（显示所有未归还记录）
 */
@WebServlet("/borrow/list")
public class BorrowListServlet extends HttpServlet {

    private final BorrowService borrowService = new BorrowService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 将未归还记录存入 request，转发到页面
        req.setAttribute("records", borrowService.getUnreturnedRecords());
        req.getRequestDispatcher("/WEB-INF/borrow_list.jsp").forward(req, resp);
    }
}