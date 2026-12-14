<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Login - FoodieExpress</title>
	<link rel="stylesheet" href="css/style.css">
</head>
<body>
	<%@ include file="navbar.jsp" %>

	<div class="auth-wrapper">
		<form class="auth-card" action="login" method="post">
			<h2>Welcome back</h2>
			<p class="auth-sub">Login to order your favourite food</p>

			<% if ("true".equals(request.getParameter("loggedOut"))) { %>
	<div class="msg success">You have been logged out successfully.</div>
<% } %>
			<% if (request.getAttribute("error") != null) { %>
				<div class="msg error"><%= request.getAttribute("error") %></div>
			<% } %>

			<label>Email</label>
			<input type="email" name="email" required>

			<label>Password</label>
			<input type="password" name="password" required>

			<button type="submit" class="btn-submit">Login</button>

			<p class="auth-switch">New here? <a href="signup">Create an account</a></p>
		</form>
	</div>
</body>
</html>