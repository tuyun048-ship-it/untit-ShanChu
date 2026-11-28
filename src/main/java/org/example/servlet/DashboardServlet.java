package org.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.service.BookService;
import org.example.service.BorrowService;
import org.example.service.ReaderService;

import java.io.IOException;
import java.io.Reader;

/**
 * 管理看板 Servlet
 * 功能：聚合 4 个统计数字，转发到 dashboard.jsp。
 * 说明：图书总数复用 BookService.getTotalCount(null, null)，避免新增 DAO 方法。
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 因为你现在暂时不要统计功能，先直接转发到 JSP 页面，保证页面能打开
        // 如果后期需要查数据，在这里调 Service 往 req.setAttribute 放值即可

        req.getRequestDispatcher("/WEB-INF/dashboard.jsp").forward(req, resp);
    }
}
