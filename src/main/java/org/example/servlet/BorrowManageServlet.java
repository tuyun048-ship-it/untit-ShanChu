package org.example.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.service.BorrowService;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * 借阅管理 Servlet（合并借书与还书）
 * 映射：/borrow/book (借书) 和 /borrow/return (还书)
 */
@WebServlet(urlPatterns = {"/borrow/book", "/borrow/return"})
public class BorrowManageServlet extends HttpServlet {

    private final BorrowService borrowService = new BorrowService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        if ("/borrow/book".equals(path)) {
            handleBorrow(req, resp);
        } else if ("/borrow/return".equals(path)) {
            handleReturn(req, resp);
        }
    }

    // ========== 1. 办理借书 ==========
    private void handleBorrow(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Integer bookId   = Integer.valueOf(req.getParameter("bookId"));
            Integer readerId = Integer.valueOf(req.getParameter("readerId"));

            borrowService.borrowBook(bookId, readerId);
            req.getSession().setAttribute("flashMsg", "借阅成功！");
        } catch (Exception e) {
            req.getSession().setAttribute("flashMsg", "借阅失败：" + e.getMessage());
        }
        // 借书成功后，留在图书列表页即可
        resp.sendRedirect(req.getContextPath() + "/book/list");
    }

    // ========== 2. 办理还书 ==========
    private void handleReturn(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Integer borrowId = Integer.valueOf(req.getParameter("borrowId"));

            // returnBook 会返回罚款金额
            BigDecimal fine = borrowService.returnBook(borrowId);

            // 拼接提示语
            String msg = (fine != null && fine.compareTo(BigDecimal.ZERO) > 0)
                    ? "还书成功，产生罚款 " + fine.stripTrailingZeros().toPlainString() + " 元"
                    : "还书成功，无罚款。";
            req.getSession().setAttribute("flashMsg", msg);

        } catch (Exception e) {
            req.getSession().setAttribute("flashMsg", "还书失败：" + e.getMessage());
        }
        // 还书成功后，重定向回未归还列表页
        resp.sendRedirect(req.getContextPath() + "/borrow/list");
    }
}