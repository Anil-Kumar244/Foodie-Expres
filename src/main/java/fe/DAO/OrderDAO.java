package fe.DAO;

import java.util.List;
import fe.Model.Order;

public interface OrderDAO {
	
	int addOrder(Order order);
	Order getOrder(int id);
	void updateOrder(Order order);
	void deleteOrder(int id);
	List<Order> getAllOrder();
	List<Order> getOrdersByUser(int userID);
	

}
