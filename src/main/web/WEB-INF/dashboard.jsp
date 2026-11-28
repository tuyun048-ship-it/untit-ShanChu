<%--
  Created by IntelliJ IDEA.
  User: xumengran
  Date: 2026/11/15
  Time: 14:16
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <title>图书馆管理系统 - 首页</title>
    <style>
        body { font-family: Arial, sans-serif; background-color: #f8f9fa; margin: 0; padding: 20px; }
        .header { display: flex; justify-content: space-between; background: white; padding: 15px 30px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); margin-bottom: 30px; border-radius: 8px; }
        .stats { display: flex; gap: 20px; justify-content: space-between; margin-bottom: 30px; }
        .stat-card { background: white; flex: 1; padding: 30px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); text-align: center; }
        .stat-card h3 { margin: 0; color: #666; font-size: 16px; }
        .stat-card h1 { margin: 10px 0 0 0; color: #007bff; font-size: 36px; }
        .nav-cards { display: flex; gap: 20px; }
        .nav-card { background: white; flex: 1; padding: 30px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); text-align: center; text-decoration: none; color: #333; transition: 0.3s;}
        .nav-card:hover { transform: translateY(-5px); box-shadow: 0 5px 15px rgba(0,0,0,0.1); color: #007bff;}
    </style>
</head>
<body>

<%-- flash 提示（如果有） --%>
<c:if test="${not empty sessionScope.flashMsg}">
    <script>alert('${sessionScope.flashMsg}');</script>
    <c:remove var="flashMsg" scope="session"/>
</c:if>

<div class="header">
    <h2>📊 管理看板</h2>
    <div>
        欢迎，${sessionScope.loginUser}！
        <a href="${pageContext.request.contextPath}/logout" style="color:red; margin-left: 15px; text-decoration: none;">退出登录</a>
    </div>
</div>

<div class="stats">
    <div class="stat-card">
        <h3>图书总数</h3>
        <h1>${bookCount}</h1>
    </div>
    <div class="stat-card">
        <h3>读者总数</h3>
        <h1>${readerCount}</h1>
    </div>
    <div class="stat-card">
        <h3>当前在借数量</h3>
        <h1 style="color: #dc3545;">${borrowingCount}</h1>
    </div>
    <%-- ★ 新增第 4 张卡：今日借阅次数 --%>
    <div class="stat-card">
        <h3>今日借阅次数</h3>
        <h1 style="color: #28a745;">${todayBorrowCount}</h1>
    </div>
</div>

<div class="nav-cards">
    <a href="${pageContext.request.contextPath}/book/list" class="nav-card">
        <h2>📚 图书管理</h2>
        <p>查询、入库、编辑</p>
    </a>
    <a href="${pageContext.request.contextPath}/reader/list" class="nav-card">
        <h2>👥 读者管理</h2>
        <p>登记、查询、删改</p>
    </a>
    <a href="${pageContext.request.contextPath}/borrow/list" class="nav-card">
        <h2>🔄 借阅流转</h2>
        <p>办理还书、查罚款</p>
    </a>
</div>

</body>
</html>