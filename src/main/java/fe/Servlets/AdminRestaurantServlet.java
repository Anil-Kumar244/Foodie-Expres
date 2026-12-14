package fe.Servlets;

import java.io.IOException;
import java.util.List;

import fe.DAOIMPL.RestaurantDAOIMPL;
import fe.Model.Restaurant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/restaurants")
public class AdminRestaurantServlet extends HttpServlet {

	private final RestaurantDAOIMPL dao = new RestaurantDAOIMPL();

	private static final String LIST = "/WEB-INF/admin/restaurants.jsp";
	private static final String FORM = "/WEB-INF/admin/restaurant-form.jsp";

	private int parseId(String text) {
		try {
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private String clean(String text) {
		return text == null ? "" : text.trim();
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String action = request.getParameter("action");

		if ("new".equals(action)) {
			request.getRequestDispatcher(FORM).forward(request, response);

		} else if ("edit".equals(action)) {
			Restaurant r = dao.getRestaurant(parseId(request.getParameter("id")));
			if (r == null) {
				response.sendRedirect("restaurants");
				return;
			}
			request.setAttribute("restaurant", r);
			request.getRequestDispatcher(FORM).forward(request, response);

		} else {
			List<Restaurant> restaurants = dao.getAllRestaurant();
			request.setAttribute("restaurants", restaurants);
			request.getRequestDispatcher(LIST).forward(request, response);
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String action = request.getParameter("action");
		if (action == null) {
			response.sendRedirect("restaurants");
			return;
		}

		switch (action) {

		case "save":
			save(request, response);
			return;

		case "toggle":
			Restaurant r = dao.getRestaurant(parseId(request.getParameter("id")));
			if (r != null) {
				r.setActive(!r.isActive());
				dao.updateRestaurant(r);
				response.sendRedirect("restaurants?msg=" + (r.isActive() ? "opened" : "closed"));
				return;
			}
			break;

		case "delete":
			int id = parseId(request.getParameter("id"));
			dao.deleteRestaurant(id);
			// the DAO hides SQL errors, so check whether the row is really gone
			if (dao.getRestaurant(id) != null) {
				response.sendRedirect("restaurants?msg=notdeleted");
			} else {
				response.sendRedirect("restaurants?msg=deleted");
			}
			return;
		}

		response.sendRedirect("restaurants");
	}

	private void save(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		int id = parseId(request.getParameter("id"));
		String name = clean(request.getParameter("name"));
		String cuisine = clean(request.getParameter("cuisineType"));
		String address = clean(request.getParameter("address"));
		String image = clean(request.getParameter("imagePath"));
		boolean active = request.getParameter("isActive") != null;

		int deliveryTime = 0;
		float rating = 0;
		String error = null;

		try {
			deliveryTime = Integer.parseInt(clean(request.getParameter("deliveryTime")));
		} catch (NumberFormatException e) {
			error = "Delivery time must be a whole number of minutes.";
		}
		try {
			rating = Float.parseFloat(clean(request.getParameter("rating")));
			rating = Math.round(rating * 10) / 10f; // the column keeps one decimal place
		} catch (NumberFormatException e) {
			if (error == null) {
				error = "Rating must be a number like 4.5.";
			}
		}

		if (error == null) {
			if (name.isEmpty() || cuisine.isEmpty() || address.isEmpty()) {
				error = "Name, cuisine and address are required.";
			} else if (name.length() > 45 || cuisine.length() > 45) {
				error = "Name and cuisine can have at most 45 characters.";
			} else if (deliveryTime < 1 || deliveryTime > 180) {
				error = "Delivery time must be between 1 and 180 minutes.";
			} else if (rating < 0 || rating > 5) {
				error = "Rating must be between 0 and 5.";
			} else if (!image.isEmpty() && (image.length() > 45
					|| !image.matches("[A-Za-z0-9._-]+\\.(jpg|jpeg|png|webp)"))) {
				error = "Image must be a file name like pizza.jpg (letters, numbers, dot, dash, underscore).";
			}
		}

		Restaurant r = new Restaurant(id, name, cuisine, deliveryTime, address, rating, active, image);

		if (error != null) {
			request.setAttribute("error", error);
			request.setAttribute("restaurant", r);
			request.getRequestDispatcher(FORM).forward(request, response);
			return;
		}

		if (id == 0) {
			dao.addRestaurant(r);
			response.sendRedirect("restaurants?msg=added");
		} else {
			dao.updateRestaurant(r);
			response.sendRedirect("restaurants?msg=updated");
		}
	}
}