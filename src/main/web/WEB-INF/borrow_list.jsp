<%--
  Created by IntelliJ IDEA.
  User: xumengran
  Date: 2026/11/15
  Time: 14:20
  To change this template use File | Settings | File Templates.
--%>
<%--
  Created by IntelliJ IDEA.
  User: xumengran
  Date: 2026/11/15
  Time: 14:20
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <title>未归还记录 - 图书馆管理系统</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        .header { display: flex; justify-content: space-between; align-items: center; }
        table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        th, td { border: 1px solid #ddd; padding: 10px; text-align: center; }
        th { background-color: #ffc107; color: #333; }
        .btn { padding: 5px 12px; text-decoration: none; border-radius: 3px; color: white; cursor: pointer; border: none; display: inline-block; font-size: 13px;}
        .btn-return { background-color: #28a745; }
        .btn-nav { background-color: #6c757d; }
    </style>
</head>
<body>

<c:if test="${not empty sessionScope.flashMsg}">
    <script>alert('${sessionScope.flashMsg}');</script>
    <c:remove var="flashMsg" scope="session"/>
</c:if>

<div class="header">
    <h2>🔄 未归还记录</h2>
    <div>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-nav">📊 返回看板</a>
        <a href="${pageContext.request.contextPath}/book/list" class="btn btn-nav">📚 图书管理</a>
        <a href="${pageContext.request.contextPath}/reader/list" class="btn btn-nav">👥 读者管理</a>
    </div>
</div>

<table>
    <tr>
        <th>借阅ID</th>
        <th>图书ID</th> <!-- 修改：原本是“图书” -->
        <th>读者ID</th> <!-- 修改：原本是“读者” -->
        <th>借阅时间</th>
        <th>操作</th>
    </tr>
    <c:forEach items="${records}" var="r">
        <tr>
            <td>${r.borrowId}</td>
            <!-- 修改：原本是《${r.bookTitle}》，现在换成直接显示 bookId -->
            <td>${r.bookId}</td>
            <!-- 修改：原本是 ${r.readerName}（ID:${r.readerId}），现在直接显示 readerId -->
            <td>${r.readerId}</td>
            <td>${r.borrowDate}</td>
            <td>
                <!-- 修改：弹窗提示里的书名换成了图书ID -->
                <form action="${pageContext.request.contextPath}/borrow/return" method="post" style="display:inline;"
                      onsubmit="return confirm('确认办理借阅ID为 ${r.borrowId} 的还书？');">
                    <input type="hidden" name="borrowId" value="${r.borrowId}">
                    <button type="submit" class="btn btn-return">还书</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty records}">
        <tr><td colspan="5" style="color:#999; padding:30px;">🎉 当前没有未归还记录。</td></tr>
    </c:if>
</table>

</body>
</html>