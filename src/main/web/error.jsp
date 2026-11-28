<%--
  Created by IntelliJ IDEA.
  User: xumengran
  Date: 2026/11/9
  Time: 08:29
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<html>
<head>
    <title>系统出错了 - 图书馆管理系统</title>
    <style>
        body { font-family: Arial, sans-serif; background-color: #f8f9fa; margin: 0; display: flex; justify-content: center; align-items: center; height: 100vh; }
        .error-box { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); text-align: center; max-width: 600px; }
        h1 { color: #dc3545; }
        .msg { background: #f8d7da; color: #721c24; padding: 15px; border-radius: 5px; margin: 20px 0; text-align: left; word-wrap: break-word; }
        .btn { display: inline-block; padding: 10px 20px; background: #007bff; color: white; text-decoration: none; border-radius: 5px; }
    </style>
</head>
<body>

<div class="error-box">
    <h1>😵 哎呀，系统开小差了</h1>
    <p>请检查您的操作，或者联系管理员。</p>

    <!-- 展示具体的错误信息 -->
    <div class="msg">
        <strong>错误详情：</strong><br>
        <%-- 如果是从 Servlet 传过来的异常信息 --%>
        ${empty errorMsg ? "未知错误，请稍后再试。" : errorMsg}

        <%-- 如果是系统抛出的原生异常（500错误） --%>
        <%
            if (request.getAttribute("javax.servlet.error.message") != null) {
                out.print("<br>" + request.getAttribute("javax.servlet.error.message"));
            }
        %>
    </div>

    <a href="${pageContext.request.contextPath}/" class="btn">🏠 返回首页</a>
</div>

</body>
</html>