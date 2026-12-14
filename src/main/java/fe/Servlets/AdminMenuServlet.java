package fe.Servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import fe.DAOIMPL.MenuDAOIMPL;
import fe.DAOIMPL.RestaurantDAOIMPL;
import fe.Model.Menu;
import fe.Model.Restaurant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/menu")
public class AdminMenuServlet extends HttpServlet {

	private final MenuDAOIMPL menuDAO = new MenuDAOIMPL();
	private final RestaurantDAOIMPL restaurantDAO = new RestaurantDAOIMPL();

	private static final String LIST = "/WEB-INF/admin/menu-list.jsp";
	private static final String FORM = "/WEB-INF/admin/menu-form.jsp";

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
			Restaurant restaurant = restaurantDAO.getRestaurant(parseId(request.getParameter("restaurantId")));
			if (restaurant == null) {
				response.sendRedirect("menu");
				return;
			}
			request.setAttribute("restaurant", restaurant);
			request.getRequestDispatcher(FORM).forward(request, response);

		} else if ("edit".equals(action)) {
			Menu item = menuDAO.getMenu(parseId(request.getParameter("id")));
			if (item == null) {
				response.sendRedirect("menu");
				return;
			}
			request.setAttribute("item", item);
			request.setAttribute("restaurant", restaurantDAO.getRestaurant(item.getRestaurantID()));
			request.getRequestDispatcher(FORM).forward(request, response);

		} else {
			List<Restaurant> restaurants = restaurantDAO.getAllRestaurant();
			int wanted = parseId(request.getParameter("restaurantId"));

			Restaurant selected = null;
			for (Restaurant r : restaurants) {
				if (r.getRestaurantID() == wanted) {
					selected = r;
				}
			}
			if (selected == null && !restaurants.isEmpty()) {
				selected = restaurants.get(0);
			}

			List<Menu> items = (selected != null)
					? menuDAO.getMenuByRestaurant(selected.getRestaurantID())
					: new ArrayList<Menu>();

			request.setAttribute("restaurants", restaurants);
			request.setAttribute("selected", selected);
			request.setAttribute("items", items);
			request.getRequestDispatcher(LIST).forward(request, response);
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String action = request.getParameter("action");
		if (action == null) {
			response.sendRedirect("menu");
			return;
		}

		switch (action) {

		case "save":
			save(request, response);
			return;

		case "toggle": {
			Menu item = menuDAO.getMenu(parseId(request.getParameter("id")));
			if (item == null) {
				break;
			}
			item.setAvailable(!item.isAvailable());
			menuDAO.updateMenu(item);
			response.sendRedirect("menu?restaurantId=" + item.getRestaurantID()
					+ "&msg=" + (item.isAvailable() ? "available" : "unavailable"));
			return;
		}

		case "delete": {
			int id = parseId(request.getParameter("id"));
			Menu item = menuDAO.getMenu(id);
			if (item == null) {
				break;
			}
			int restaurantId = item.getRestaurantID();
			menuDAO.deleteMenu(id);
			// the DAO hides SQL errors, so check whether the row is really gone
			String result = (menuDAO.getMenu(id) != null) ? "notdeleted" : "deleted";
			response.sendRedirect("menu?restaurantId=" + restaurantId + "&msg=" + result);
			return;
		}
		}

		response.sendRedirect("menu");
	}

	private void save(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		int id = parseId(request.getParameter("id"));
		int restaurantId = parseId(request.getParameter("restaurantId"));

		Restaurant restaurant = restaurantDAO.getRestaurant(restaurantId);
		if (restaurant == null) {
			response.sendRedirect("menu");
			return;
		}

		String name = clean(request.getParameter("itemName"));
		String description = clean(request.getParameter("description"));
		String image = clean(request.getParameter("imagePath"));
		boolean available = request.getParameter("isAvailable") != null;

		double price = 0;
		String error = null;

		try {
			price = Double.parseDouble(clean(request.getParameter("price")));
			price = Math.round(price * 100) / 100.0; // two decimal places
		} catch (NumberFormatException e) {
			error = "Price must be a number like 249.50.";
		}

		if (error == null) {
			if (name.isEmpty()) {
				error = "Item name is required.";
			} else if (name.length() > 100) {
				error = "Item name can have at most 100 characters.";
			} else if (price <= 0 || price > 99999.99) {
				error = "Price must be more than 0 and at most 99999.99.";
			} else if (!image.isEmpty() && (image.length() > 100
					|| !image.matches("[A-Za-z0-9._-]+\\.(jpg|jpeg|png|webp)"))) {
				error = "Image must be a file name like paneer.jpg (letters, numbers, dot, dash, underscore).";
			}
		}

		Menu item = new Menu(id, restaurantId, name, description, price, available, image);

		if (error != null) {
			request.setAttribute("error", error);
			request.setAttribute("item", item);
			request.setAttribute("restaurant", restaurant);
			request.getRequestDispatcher(FORM).forward(request, response);
			return;
		}

		if (id == 0) {
			menuDAO.addMenu(item);
			response.sendRedirect("menu?restaurantId=" + restaurantId + "&msg=added");
		} else {
			menuDAO.updateMenu(item);
			response.sendRedirect("menu?restaurantId=" + restaurantId + "&msg=updated");
		}
	}
}