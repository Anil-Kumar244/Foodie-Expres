package fe.Servlets;

import java.io.IOException;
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

@WebServlet("/menu")
public class MenuServlet extends HttpServlet {

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String idParam = request.getParameter("restaurantId");

		if (idParam == null) {
			response.sendRedirect("home");
			return;
		}

		int restaurantId;
		try {
			restaurantId = Integer.parseInt(idParam);
		} catch (NumberFormatException e) {
			response.sendRedirect("home");
			return;
		}

		RestaurantDAOIMPL restaurantDAO = new RestaurantDAOIMPL();
		Restaurant restaurant = restaurantDAO.getRestaurant(restaurantId);

		if (restaurant == null) {
			response.sendRedirect("home");
			return;
		}

		MenuDAOIMPL menuDAO = new MenuDAOIMPL();
		List<Menu> menuList = menuDAO.getMenuByRestaurant(restaurantId);

		request.setAttribute("restaurant", restaurant);
		request.setAttribute("menuList", menuList);
		request.getRequestDispatcher("menu.jsp").forward(request, response);
	}
}