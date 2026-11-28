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
    <title>编辑读者 - 图书馆管理系统</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 40px; }
        .form-container { max-width: 400px; padding: 20px; border: 1px solid #ddd; border-radius: 8px; background: #f9f9f9; }
        .form-group { margin-bottom: 15px; }
        .form-group label { display: block; margin-bottom: 5px; font-weight: bold; }
        .form-group input { width: 100%; padding: 8px; box-sizing: border-box; border: 1px solid #ccc; border-radius: 4px; }
        .btn-submit { background-color: #17a2b8; color: white; padding: 10px 15px; border: none; border-radius: 4px; cursor: pointer; width: 100%; font-size: 16px;}
        .btn-back { display: inline-block; margin-top: 15px; text-decoration: none; color: #007bff; }
        .error-msg { color: red; background: #ffe6e6; padding: 10px; margin-bottom: 15px; border-radius: 4px; border: 1px solid red; }
    </style>
</head>
<body>

<div class="form-container">
    <h2>✏️ 编辑读者（ID: ${reader.readerId}）</h2>

    <c:if test="${not empty errorMsg}">
        <div class="error-msg">${errorMsg}</div>
    </c:if>

    <form action="${pageContext.request.contextPath}/reader/edit" method="post">
        <input type="hidden" name="id" value="${reader.readerId}">

        <div class="form-group">
            <label>姓名 (必填)</label>
            <input type="text" name="name" required value="${reader.readerName}">
        </div>
        <div class="form-group">
            <label>电话</label>
            <input type="text" name="phone" value="${reader.readerPhone}">
        </div>

        <button type="submit" class="btn-submit">保存修改</button>
    </form>

    <a href="${pageContext.request.contextPath}/reader/list" class="btn-back">⬅ 返回读者列表</a>
</div>

</body>
</html>