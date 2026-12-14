package fe.DAO;

import java.util.List;
import fe.Model.OrderItem;

public interface OrderItemDAO {
	
	void addOrderItem(OrderItem orderItem);
	OrderItem getOrderItem(int id);
	void updateOrderItem(OrderItem orderItem);
	void deleteOrderItem(int id);
	List<OrderItem> getAllOrderItem();
	List<OrderItem> getOrderItemsByOrder(int orderID);
	

}
