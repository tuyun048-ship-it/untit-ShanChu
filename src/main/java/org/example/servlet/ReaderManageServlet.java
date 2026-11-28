package org.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.entity.Reader;
import org.example.service.ReaderService;

import java.io.IOException;

/**
 * 读者管理综合 Servlet（合并“编辑”与“删除”）
 * 映射两个路径：/reader/edit 和 /reader/delete
 */
@WebServlet(urlPatterns = {"/reader/edit", "/reader/delete"})
public class ReaderManageServlet extends HttpServlet {

    private final ReaderService readerService = new ReaderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 根据请求的路径，决定是走“删除”还是“回显编辑页”
        String path = req.getServletPath();

        if ("/reader/delete".equals(path)) {
            // 走删除逻辑
            handleDelete(req, resp);
        } else {
            // 走编辑回显逻辑
            handleEditForm(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 编辑表单的提交是 POST
        handleUpdate(req, resp);
    }

    // ========== 1. 处理删除 ==========
    private void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Integer id = Integer.valueOf(req.getParameter("id"));
            readerService.deleteReader(id);
            req.getSession().setAttribute("flashMsg", "删除成功！");
        } catch (Exception e) {
            // 如果有未还书，Service 会抛异常，这里捕获并弹窗拦截
            req.getSession().setAttribute("flashMsg", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/reader/list");
    }

    // ========== 2. 处理编辑回显 ==========
    private void handleEditForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Integer id = Integer.valueOf(req.getParameter("id"));
            Reader reader = readerService.getReaderById(id);

            if (reader == null) {
                req.getSession().setAttribute("flashMsg", "读者不存在！");
                resp.sendRedirect(req.getContextPath() + "/reader/list");
                return;
            }

            req.setAttribute("reader", reader);
            req.getRequestDispatcher("/WEB-INF/reader_edit.jsp").forward(req, resp);
        } catch (Exception e) {
            req.getSession().setAttribute("flashMsg", "查询失败：" + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/reader/list");
        }
    }

    // ========== 3. 处理保存修改 ==========
    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            Integer id    = Integer.valueOf(req.getParameter("id"));
            String  name  = req.getParameter("name");
            String  phone = req.getParameter("phone");

            Reader reader = readerService.getReaderById(id);
            if (reader == null) {
                throw new RuntimeException("读者不存在");
            }
            reader.setReaderName(name);
            reader.setReaderPhone(phone);

            readerService.updateReaderInfo(reader);

            req.getSession().setAttribute("flashMsg", "修改成功！");
            resp.sendRedirect(req.getContextPath() + "/reader/list");

        } catch (Exception e) {
            // 失败：回显表单错误信息
            req.setAttribute("errorMsg", e.getMessage());

            // 错误回显时，也要把修改后的对象传回去，让用户不用重新输入
            Reader reader = new Reader();
            reader.setReaderId(Integer.valueOf(req.getParameter("id")));
            reader.setReaderName(req.getParameter("name"));
            reader.setReaderPhone(req.getParameter("phone"));
            req.setAttribute("reader", reader);

            req.getRequestDispatcher("/WEB-INF/reader_edit.jsp").forward(req, resp);
        }
    }
}