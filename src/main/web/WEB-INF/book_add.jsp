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
    <title>新书入库 - 图书馆管理系统</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 40px; }
        .form-container { max-width: 500px; padding: 20px; border: 1px solid #ddd; border-radius: 8px; background: #f9f9f9; }
        .form-group { margin-bottom: 15px; }
        .form-group label { display: block; margin-bottom: 5px; font-weight: bold; }
        .form-group input { width: 100%; padding: 8px; box-sizing: border-box; border: 1px solid #ccc; border-radius: 4px; }
        .btn-submit { background-color: #28a745; color: white; padding: 10px 15px; border: none; border-radius: 4px; cursor: pointer; width: 100%; font-size: 16px;}
        .btn-back { display: inline-block; margin-top: 15px; text-decoration: none; color: #007bff; }
        .error-msg { color: red; background: #ffe6e6; padding: 10px; margin-bottom: 15px; border-radius: 4px; border: 1px solid red; }
    </style>
</head>
<body>

<div class="form-container">
    <h2>📝 新书入库</h2>

    <!-- 错误提示 -->
    <c:if test="${not empty errorMsg}">
        <div class="error-msg">${errorMsg}</div>
    </c:if>

    <form action="${pageContext.request.contextPath}/book/add" method="post">
        <div class="form-group">
            <label>ISBN (必填，需唯一)</label>
            <input type="text" name="isbn" required value="${param.isbn}">
        </div>
        <div class="form-group">
            <label>书名 (必填)</label>
            <input type="text" name="title" required value="${param.title}">
        </div>
        <div class="form-group">
            <label>作者</label>
            <input type="text" name="author" value="${param.author}">
        </div>
        <div class="form-group">
            <label>价格 (元)</label>
            <input type="number" step="0.01" name="price" value="${param.price}">
        </div>
        <div class="form-group">
            <label>入库库存 (必填，不能为负)</label>
            <input type="number" name="stock" min="0" required value="${param.stock}">
        </div>
        <div class="form-group">
            <label>分类</label>
            <input type="text" name="category" value="${param.category}">
        </div>

        <button type="submit" class="btn-submit">确认入库</button>
    </form>

    <a href="${pageContext.request.contextPath}/book/list" class="btn-back">⬅ 返回列表</a>
</div>

</body>
</html>