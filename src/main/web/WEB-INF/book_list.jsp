<%--
  Created by IntelliJ IDEA.
  User: xumengran
  Date: 2026/11/9
  Time: 08:29
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <title>图书列表 - 图书馆管理系统</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        .header { display: flex; justify-content: space-between; align-items: center; }
        .search-box { margin: 20px 0; padding: 10px; background: #f4f4f4; border-radius: 5px; }
        table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: center; vertical-align: middle; }
        th { background-color: #007bff; color: white; }
        .btn { padding: 5px 10px; text-decoration: none; border-radius: 3px; color: white; cursor: pointer; border: none; display: inline-block; font-size: 13px;}
        .btn-add { background-color: #28a745; }
        .btn-borrow { background-color: #ffc107; color: black; }
        .btn-edit { background-color: #17a2b8; }
        .btn-stock { background-color: #6f42c1; }
        .btn-del { background-color: #dc3545; }
        .btn-nav { background-color: #6c757d; }
        .pagination { margin-top: 20px; text-align: center; }
        .inline-form { display: inline-block; margin: 2px 0; }
        .stock-input { width: 55px; padding: 4px; }
        .reader-input { width: 70px; padding: 4px; }
    </style>
</head>
<body>

<%-- ====== 顶部 flash 弹窗（拦截删除、还书罚款等） ====== --%>
<c:if test="${not empty sessionScope.flashMsg}">
    <script>alert('${sessionScope.flashMsg}');</script>
    <c:remove var="flashMsg" scope="session"/>
</c:if>

<div class="header">
    <h2>📚 图书管理</h2>
    <div>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-nav">📊 返回看板</a>
        <a href="${pageContext.request.contextPath}/book/add" class="btn btn-add">➕ 新书入库</a>
        <a href="${pageContext.request.contextPath}/reader/list" class="btn btn-nav">👥 读者管理</a>
        <a href="${pageContext.request.contextPath}/borrow/list" class="btn btn-nav">🔄 借阅记录</a>
    </div>
</div>

<!-- 搜索表单 -->
<div class="search-box">
    <form action="${pageContext.request.contextPath}/book/list" method="get">
        关键词(书名/作者): <input type="text" name="keyword" value="${keyword}">
        分类: <input type="text" name="category" value="${category}">
        <button type="submit" class="btn" style="background:#007bff;">🔍 搜索</button>
        <a href="${pageContext.request.contextPath}/book/list" style="margin-left: 10px; color: #666; text-decoration: none;">重置</a>
    </form>
</div>

<!-- 数据表格 -->
<table>
    <tr>
        <th>ID</th><th>ISBN</th><th>书名</th><th>作者</th><th>价格</th><th>库存</th><th>分类</th><th style="min-width:340px;">操作</th>
    </tr>
    <c:forEach items="${books}" var="book">
        <tr>
            <td>${book.bookId}</td>
            <td>${book.bookIsbn}</td>
            <td>${book.bookTitle}</td>
            <td>${book.bookAuthor}</td>
            <td>¥${book.bookPrice}</td>
            <td>${book.bookStock}</td>
            <td>${book.bookCategory}</td>
            <td>
                    <%-- 借书：填读者ID → 提交 → /borrow/book --%>
                <form action="${pageContext.request.contextPath}/borrow/book" method="post"
                      class="inline-form" onsubmit="return confirm('确认借阅《${book.bookTitle}》吗？');">
                    <input type="hidden" name="bookId" value="${book.bookId}">
                    <input type="number" name="readerId" min="1" placeholder="读者ID" required class="reader-input">
                    <button type="submit" class="btn btn-borrow">借阅</button>
                </form>

                    <%-- 改库存：填新库存 → 提交 → /book/stock --%>
                <form action="${pageContext.request.contextPath}/book/stock" method="post" class="inline-form">
                    <input type="hidden" name="bookId" value="${book.bookId}">
                    <input type="number" name="newStock" min="0" placeholder="新库存" required class="stock-input">
                    <button type="submit" class="btn btn-stock">改库存</button>
                </form>

                    <%-- 编辑：跳转 /book/edit?id=xx --%>
                <a href="${pageContext.request.contextPath}/book/edit?id=${book.bookId}"
                   class="btn btn-edit">编辑</a>

                    <%-- 删除：跳转 /book/delete?id=xx，后台校验未还记录 --%>
                <a href="${pageContext.request.contextPath}/book/delete?id=${book.bookId}"
                   class="btn btn-del"
                   onclick="return confirm('确认删除图书《${book.bookTitle}》？');">删除</a>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty books}">
        <tr><td colspan="8">暂无数据，请更换搜索条件或点击入库添加。</td></tr>
    </c:if>
</table>

<!-- 分页（改用 totalPage / totalCount，Servlet 需配合传） -->
<div class="pagination">
    <c:if test="${currentPage > 1}">
        <a href="${pageContext.request.contextPath}/book/list?page=${currentPage - 1}&keyword=${keyword}&category=${category}"
           class="btn" style="background:#6c757d;">⬅ 上一页</a>
    </c:if>

    <span style="margin: 0 10px;">第 ${currentPage} / ${totalPage} 页（共 ${totalCount} 条）</span>

    <c:if test="${currentPage < totalPage}">
        <a href="${pageContext.request.contextPath}/book/list?page=${currentPage + 1}&keyword=${keyword}&category=${category}"
           class="btn" style="background:#6c757d;">下一页 ➡</a>
    </c:if>
</div>

</body>
</html>