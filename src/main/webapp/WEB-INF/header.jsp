<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<div style="display:flex; gap:12px; align-items:center; padding:10px; border-bottom:1px solid #eee">
    <a href="${pageContext.request.contextPath}/">Trang chủ</a>
    <a href="${pageContext.request.contextPath}/users">Users</a>
    <a href="${pageContext.request.contextPath}/products">Products</a>
    <a href="${pageContext.request.contextPath}/categories">Categories</a>
</div>
<script>
    window.CTX='${pageContext.request.contextPath}';
    window.GQL = window.CTX + '/graphql';
</script>
