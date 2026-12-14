package fe.Servlets;

import java.io.IOException;

import org.mindrot.jbcrypt.BCrypt;

import fe.DAOIMPL.UserDAOIMPL;
import fe.Model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.getRequestDispatcher("login.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String email = request.getParameter("email").trim();
		String password = request.getParameter("password");

		UserDAOIMPL userDAO = new UserDAOIMPL();
		User user = userDAO.getUserByEmail(email);

		boolean passwordOk = false;
		if (user != null) {
			try {
				passwordOk = BCrypt.checkpw(password, user.getPassword());
			} catch (IllegalArgumentException e) {
				// the stored password is not a BCrypt hash (an old account)
				passwordOk = false;
			}
		}

		if (passwordOk) {
			// start a fresh session, so an old session id can't be reused
			HttpSession old = request.getSession(false);
			if (old != null) {
				old.invalidate();
			}
			HttpSession session = request.getSession(true);
			session.setAttribute("user", user);

			String role = user.getRole();
			if ("admin".equalsIgnoreCase(role)) {
				response.sendRedirect("admin/dashboard");
			} else if ("deliveryAgent".equalsIgnoreCase(role)) {
				response.sendRedirect("agent/dashboard");
			} else {
				response.sendRedirect("home");
			}
		} else {
			request.setAttribute("error", "Invalid email or password.");
			request.getRequestDispatcher("login.jsp").forward(request, response);
		}
	}
}