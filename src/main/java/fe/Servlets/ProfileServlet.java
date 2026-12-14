package fe.Servlets;

import java.io.IOException;

import fe.DAOIMPL.UserDAOIMPL;
import fe.Model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// stops the browser from showing this page again with the Back button after logout
		response.setHeader("Cache-Control", "no-store");

		User user = (User) request.getSession().getAttribute("user");
		if (user == null) {
			response.sendRedirect("login");
			return;
		}
		request.getRequestDispatcher("profile.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession();
		User user = (User) session.getAttribute("user");
		if (user == null) {
			response.sendRedirect("login");
			return;
		}

		String name = request.getParameter("name").trim();
		String phoneText = request.getParameter("phone").trim();
		String address = request.getParameter("address").trim();

		String error = null;
		if (name.isEmpty()) {
			error = "Name cannot be empty.";
		} else if (!phoneText.matches("\\d{10}")) {
			error = "Enter a valid 10-digit phone number.";
		}

		if (error != null) {
			request.setAttribute("error", error);
			request.getRequestDispatcher("profile.jsp").forward(request, response);
			return;
		}

		user.setName(name);
		user.setPhone(Long.parseLong(phoneText));
		user.setAddress(address);

		new UserDAOIMPL().updateUser(user);   // ADAPT: use your own update method name
		session.setAttribute("user", user);

		response.sendRedirect("profile?updated=true");
	}
}