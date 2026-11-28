package org.example.servlet;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.service.ReaderService;

import java.io.IOException;

@WebServlet("/reader/list")
public class ReaderListServlet extends HttpServlet {

    private final ReaderService readerService = new ReaderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 把所有读者查出来放进 request 域
        req.setAttribute("readers", readerService.getAllReaders());
        // 转发到 JSP 页面
        req.getRequestDispatcher("/WEB-INF/reader_list.jsp").forward(req, resp);
    }
}