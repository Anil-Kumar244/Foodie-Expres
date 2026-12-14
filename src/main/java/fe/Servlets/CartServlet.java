package fe.Servlets;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import fe.DAOIMPL.MenuDAOIMPL;
import fe.Model.CartItem;
import fe.Model.Menu;
import fe.Model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setHeader("Cache-Control", "no-store");

		if (request.getSession().getAttribute("user") == null) {
			response.sendRedirect("login");
			return;
		}
		request.getRequestDispatcher("cart.jsp").forward(request, response);
	}

	@SuppressWarnings("unchecked")
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession();
		User user = (User) session.getAttribute("user");

		if (user == null) {
			response.sendRedirect("login");
			return;
		}

		Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
		if (cart == null) {
			cart = new LinkedHashMap<>();
			session.setAttribute("cart", cart);
		}

		String action = request.getParameter("action");
		if (action == null) {
			action = "add";
		}

		String menuParam = request.getParameter("menuId");
		int menuId = 0;
		if (menuParam != null) {
			try {
				menuId = Integer.parseInt(menuParam);
			} catch (NumberFormatException e) {
				response.sendRedirect("cart");
				return;
			}
		}

		switch (action) {

		case "add":
			Menu menu = new MenuDAOIMPL().getMenu(menuId);
			if (menu != null && menu.isAvailable()) {
				if (!cart.isEmpty()
						&& cart.values().iterator().next().getRestaurantID() != menu.getRestaurantID()) {
					cart.clear();
				}
				CartItem existing = cart.get(menuId);
				if (existing != null) {
					existing.setQuantity(existing.getQuantity() + 1);
				} else {
					cart.put(menuId, new CartItem(menuId, menu.getRestaurantID(),
							menu.getItemName(), menu.getPrice(), 1));
				}
			}
			break;

		case "increase":
			if (cart.containsKey(menuId)) {
				CartItem item = cart.get(menuId);
				item.setQuantity(item.getQuantity() + 1);
			}
			break;

		case "decrease":
			if (cart.containsKey(menuId)) {
				CartItem item = cart.get(menuId);
				if (item.getQuantity() > 1) {
					item.setQuantity(item.getQuantity() - 1);
				} else {
					cart.remove(menuId);
				}
			}
			break;

		case "remove":
			cart.remove(menuId);
			break;

		case "clear":
			cart.clear();
			break;
		}

		// if the request came from the menu page, go back to that menu
		String from = request.getParameter("from");
		String restaurantParam = request.getParameter("restaurantId");
		if ("menu".equals(from) && restaurantParam != null) {
			try {
				int restaurantId = Integer.parseInt(restaurantParam);
				response.sendRedirect("menu?restaurantId=" + restaurantId);
				return;
			} catch (NumberFormatException e) {
				// fall through to the cart page
			}
		}

		response.sendRedirect("cart");
	}
}