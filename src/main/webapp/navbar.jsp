<%@ page import="fe.Model.User, fe.Utility.HtmlUtil" %>
<%
	User loggedUser = (User) session.getAttribute("user");
%>
<header class="navbar">
	<a href="<%= request.getContextPath() %>/home" class="logo">Foodie<span>Express</span></a>
	<nav class="nav-links">
		<a href="<%= request.getContextPath() %>/home">Home</a>
		<a href="<%= request.getContextPath() %>/cart">Cart</a>
		<a href="<%= request.getContextPath() %>/orders">My Orders</a>
		<a href="<%= request.getContextPath() %>/profile">Profile</a>
		<% if (loggedUser != null && "admin".equalsIgnoreCase(loggedUser.getRole())) { %>
			<a href="<%= request.getContextPath() %>/admin/dashboard">Admin</a>
		<% } %>
		<% if (loggedUser != null && "deliveryAgent".equalsIgnoreCase(loggedUser.getRole())) { %>
			<a href="<%= request.getContextPath() %>/agent/dashboard">Deliveries</a>
		<% } %>
	</nav>
	<div class="nav-auth">
		<% if (loggedUser == null) { %>
			<a href="<%= request.getContextPath() %>/login" class="btn-outline">Login</a>
			<a href="<%= request.getContextPath() %>/signup" class="btn-solid">Sign Up</a>
		<% } else { %>
			<span class="hello">Hi, <%= HtmlUtil.escape(loggedUser.getName()) %></span>
			<a href="<%= request.getContextPath() %>/logout" class="btn-outline">Logout</a>
		<% } %>
	</div>
</header>