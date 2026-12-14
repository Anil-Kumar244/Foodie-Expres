package fe.Servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fe.DAOIMPL.MenuDAOIMPL;
import fe.DAOIMPL.OrderDAOIMPL;
import fe.DAOIMPL.RestaurantDAOIMPL;
import fe.Model.Menu;
import fe.Model.Order;
import fe.Model.Restaurant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		List<Restaurant> restaurants = new RestaurantDAOIMPL().getAllRestaurant();
		List<Menu> menuItems = new MenuDAOIMPL().getAllMenu();
		List<Order> orders = new OrderDAOIMPL().getAllOrder();

		Map<Integer, String> restaurantNames = new HashMap<>();
		for (Restaurant r : restaurants) {
			restaurantNames.put(r.getRestaurantID(), r.getName());
		}

		double revenue = 0;
		int pending = 0;
		for (Order o : orders) {
			if (!"CANCELLED".equals(o.getStatus())) {
				revenue += o.getTotalAmount();
			}
			if ("PLACED".equals(o.getStatus())) {
				pending++;
			}
		}

		// newest first, then keep the latest 5
		orders.sort((a, b) -> Integer.compare(b.getOrderID(), a.getOrderID()));
		List<Order> recentOrders = orders.size() > 5
				? new ArrayList<>(orders.subList(0, 5)) : orders;

		request.setAttribute("restaurantCount", restaurants.size());
		request.setAttribute("menuCount", menuItems.size());
		request.setAttribute("orderCount", orders.size());
		request.setAttribute("pendingCount", pending);
		request.setAttribute("revenue", revenue);
		request.setAttribute("recentOrders", recentOrders);
		request.setAttribute("restaurantNames", restaurantNames);

		request.getRequestDispatcher("/WEB-INF/admin/dashboard.jsp").forward(request, response);
	}
}