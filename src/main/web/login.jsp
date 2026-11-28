<%--
  Created by IntelliJ IDEA.
  User: xumengran
  Date: 2026/11/15
  Time: 00:43
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>管理员登录</title>
    <style>
        body { display: flex; justify-content: center; align-items: center; height: 100vh; background: #f0f2f5; font-family: Arial; }
        .login-box { background: white; padding: 30px; border-radius: 8px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); width: 300px; }
        .login-box h2 { text-align: center; margin-bottom: 20px; }
        input { width: 100%; padding: 10px; margin-bottom: 15px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box; }
        button { width: 100%; padding: 10px; background: #007bff; color: white; border: none; border-radius: 4px; cursor: pointer; }
        .error { color: red; text-align: center; margin-bottom: 10px; font-size: 14px;}
    </style>
</head>
<body>
<div class="login-box">
    <h2>📚 图书馆后台</h2>
    <div class="error">${errorMsg}</div>
    <form action="${pageContext.request.contextPath}/login" method="post">
        <input type="text" name="username" placeholder="管理员账号 (admin)" required>
        <input type="password" name="password" placeholder="密码 (123456)" required>
        <button type="submit">登 录</button>
    </form>
</div>
</body>
</html>