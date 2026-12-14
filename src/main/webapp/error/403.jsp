<%@ page contentType="text/html; charset=UTF-8" session="false" %>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Access denied - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="auth-page">
	<div class="error-wrap">
		<div class="error-card">
			<div class="error-code">403</div>
			<h2>Access denied</h2>
			<p>You do not have permission to open this page.</p>
			<a href="<%= request.getContextPath() %>/home" class="btn-submit-link">Back to home</a>
		</div>
	</div>
</body>
</html>