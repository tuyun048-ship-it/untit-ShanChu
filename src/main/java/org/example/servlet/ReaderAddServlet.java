package org.example.servlet;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.entity.Reader;
import org.example.service.ReaderService;

import java.io.IOException;

@WebServlet("/reader/add")
public class ReaderAddServlet extends HttpServlet {

    private final ReaderService readerService = new ReaderService();

    // GET 请求：跳转到添加表单
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/reader_add.jsp").forward(req, resp);
    }

    // POST 请求：处理表单提交
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        try {
            // 1. 接收参数
            String name  = req.getParameter("name");
            String phone = req.getParameter("phone");

            // 2. 封装实体
            Reader reader=new Reader();
            reader.setReaderName(name);
            reader.setReaderPhone(phone);

            // 3. 调用 Service 保存（内部会校验电话唯一）
            readerService.registerReader(reader);

            // 4. 成功：重定向回列表页
            resp.sendRedirect(req.getContextPath() + "/reader/list");

        } catch (Exception e) {
            // 5. 失败：把错误信息回显到表单
            req.setAttribute("errorMsg", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/reader_add.jsp").forward(req, resp);
        }
    }
}