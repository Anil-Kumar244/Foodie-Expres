<%@ page contentType="text/html; charset=UTF-8" session="false" %>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Page not found - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="auth-page">
	<div class="error-wrap">
		<div class="error-card">
			<div class="error-code">404</div>
			<h2>Page not found</h2>
			<p>The page you are looking for does not exist or has been moved.</p>
			<a href="<%= request.getContextPath() %>/home" class="btn-submit-link">Back to home</a>
		</div>
	</div>
</body>
</html>