<%--
  Created by IntelliJ IDEA.
  User: xumengran
  Date: 2026/11/15
  Time: 14:18
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <title>读者管理 - 图书馆管理系统</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        .header { display: flex; justify-content: space-between; align-items: center; }
        table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        th, td { border: 1px solid #ddd; padding: 10px; text-align: center; }
        th { background-color: #007bff; color: white; }
        .btn { padding: 5px 10px; text-decoration: none; border-radius: 3px; color: white; cursor: pointer; border: none; display: inline-block; font-size: 13px;}
        .btn-add { background-color: #28a745; }
        .btn-edit { background-color: #17a2b8; }
        .btn-del { background-color: #dc3545; }
        .btn-nav { background-color: #6c757d; }
    </style>
</head>
<body>

<c:if test="${not empty sessionScope.flashMsg}">
    <script>alert('${sessionScope.flashMsg}');</script>
    <c:remove var="flashMsg" scope="session"/>
</c:if>

<div class="header">
    <h2>👥 读者管理</h2>
    <div>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-nav">📊 返回看板</a>
        <a href="${pageContext.request.contextPath}/reader/add" class="btn btn-add">➕ 登记读者</a>
        <a href="${pageContext.request.contextPath}/book/list" class="btn btn-nav">📚 图书管理</a>
        <a href="${pageContext.request.contextPath}/borrow/list" class="btn btn-nav">🔄 借阅记录</a>
    </div>
</div>

<table>
    <tr>
        <th>ID</th><th>姓名</th><th>电话</th><th style="min-width:160px;">操作</th>
    </tr>
    <c:forEach items="${readers}" var="r">
        <tr>
            <td>${r.readerId}</td>
            <td>${r.readerName}</td>
            <td>${r.readerPhone}</td>
            <td>
                <a href="${pageContext.request.contextPath}/reader/edit?id=${r.readerId}"
                   class="btn btn-edit">编辑</a>
                <a href="${pageContext.request.contextPath}/reader/delete?id=${r.readerId}"
                   class="btn btn-del"
                   onclick="return confirm('确认删除读者【${r.readerName}】？');">删除</a>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty readers}">
        <tr><td colspan="4">暂无读者，点击右上角登记添加。</td></tr>
    </c:if>
</table>

</body>
</html>