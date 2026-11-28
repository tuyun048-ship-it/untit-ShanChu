package org.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.entity.Book;
import org.example.service.BookService;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * 图书管理综合 Servlet
 * 合并了：编辑回显、保存修改、改库存、删除图书
 * 映射路径：/book/edit, /book/stock, /book/delete
 */
@WebServlet(urlPatterns = {"/book/edit", "/book/stock", "/book/delete"})
public class BookManageServlet extends HttpServlet {

    private final BookService bookService = new BookService();

    /**
     * 处理 GET 请求：
     * /book/edit   → 回显表单
     * /book/delete → 删除图书
     * /book/stock  → 不支持 GET，重定向（防止浏览器地址栏直接敲）
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();

        if ("/book/edit".equals(path)) {
            handleEditForm(req, resp);
        } else if ("/book/delete".equals(path)) {
            handleDelete(req, resp);
        } else {
            // 如果是通过 GET 访问 /book/stock，直接重定向回列表
            resp.sendRedirect(req.getContextPath() + "/book/list");
        }
    }

    /**
     * 处理 POST 请求：
     * /book/edit  → 保存修改
     * /book/stock → 修改库存
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        if ("/book/edit".equals(path)) {
            handleUpdate(req, resp);
        } else if ("/book/stock".equals(path)) {
            handleStock(req, resp);
        } else {
            // 如果是通过 POST 访问 /book/delete，也允许删除（以防前端改成 POST）
            handleDelete(req, resp);
        }
    }

    // ==========================================
    // ========== 1. 编辑回显（GET） ============
    // ==========================================
    private void handleEditForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Integer id = Integer.valueOf(req.getParameter("id"));
            Book book = bookService.getBookById(id);

            if (book == null) {
                req.getSession().setAttribute("flashMsg", "图书不存在！");
                resp.sendRedirect(req.getContextPath() + "/book/list");
                return;
            }

            req.setAttribute("book", book);
            req.getRequestDispatcher("/WEB-INF/book_edit.jsp").forward(req, resp);
        } catch (Exception e) {
            req.getSession().setAttribute("flashMsg", "查询失败：" + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/book/list");
        }
    }

    // ==========================================
    // ========== 2. 保存修改（POST） ===========
    // ==========================================
    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Integer id       = Integer.valueOf(req.getParameter("id"));
            String  isbn     = req.getParameter("isbn");
            String  title    = req.getParameter("title");
            String  author   = req.getParameter("author");
            BigDecimal price = new BigDecimal(req.getParameter("price"));
            int     stock    = Integer.parseInt(req.getParameter("stock"));
            String  category = req.getParameter("category");

            Book book = bookService.getBookById(id);
            if (book == null) {
                throw new RuntimeException("图书不存在");
            }
            book.setBookIsbn(isbn);
            book.setBookTitle(title);
            book.setBookAuthor(author);
            book.setBookPrice(price);
            book.setBookStock(stock);
            book.setBookCategory(category);

            bookService.updateBookInfo(book);

            req.getSession().setAttribute("flashMsg", "修改成功！");
            resp.sendRedirect(req.getContextPath() + "/book/list");

        } catch (Exception e) {
            // 失败：回显错误并保留用户输入
            req.setAttribute("errorMsg", e.getMessage());

            // 为了防报错，把用户输的临时对象传回去
            Book book = new Book();
            try { book.setBookId(Integer.valueOf(req.getParameter("id"))); } catch (Exception ignored) {}
            book.setBookIsbn(req.getParameter("isbn"));
            book.setBookTitle(req.getParameter("title"));
            book.setBookAuthor(req.getParameter("author"));
            try { book.setBookPrice(new BigDecimal(req.getParameter("price"))); } catch (Exception ignored) {}
            try { book.setBookStock(Integer.valueOf(req.getParameter("stock"))); } catch (Exception ignored) {}
            book.setBookCategory(req.getParameter("category"));

            req.setAttribute("book", book);
            req.getRequestDispatcher("/WEB-INF/book_edit.jsp").forward(req, resp);
        }
    }

    // ==========================================
    // ========== 3. 改库存（POST） =============
    // ==========================================
    private void handleStock(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Integer bookId   = Integer.valueOf(req.getParameter("bookId"));
            int     newStock = Integer.parseInt(req.getParameter("newStock"));

            bookService.updateStock(bookId, newStock);

            req.getSession().setAttribute("flashMsg", "库存已更新为 " + newStock);
        } catch (Exception e) {
            req.getSession().setAttribute("flashMsg", "调整失败：" + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/book/list");
    }

    // ==========================================
    // ========== 4. 删除图书（GET/POST） =======
    // ==========================================
    private void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Integer id = Integer.valueOf(req.getParameter("id"));
            bookService.deleteBook(id);
            req.getSession().setAttribute("flashMsg", "删除成功！");
        } catch (Exception e) {
            // 有未还记录，Service 会抛异常，这里弹窗拦截
            req.getSession().setAttribute("flashMsg", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/book/list");
    }
}