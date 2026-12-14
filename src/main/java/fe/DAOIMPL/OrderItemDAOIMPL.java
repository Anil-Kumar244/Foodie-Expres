package fe.DAOIMPL;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import fe.DAO.OrderItemDAO;
import fe.Model.OrderItem;
import fe.Utility.DBConnection;

public class OrderItemDAOIMPL implements OrderItemDAO {

	
	private OrderItem getOrderItemFromResultSet(ResultSet res) throws SQLException {
		return new OrderItem(
				res.getInt("OrderItemID"),
				res.getInt("OrderID"),
				res.getInt("MenuID"),
				res.getInt("Quantity"),
				res.getDouble("ItemTotal"));
	}
	
	@Override
	public void addOrderItem(OrderItem orderItem) {
		
		String sql = "INSERT INTO OrderItem (OrderID, MenuID, Quantity, ItemTotal) VALUES (?, ?, ?, ?)";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, orderItem.getOrderID());
			ps.setInt(2, orderItem.getMenuID());
			ps.setInt(3, orderItem.getQuantity());
			ps.setDouble(4, orderItem.getItemTotal());

			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public OrderItem getOrderItem(int id) {
		
		OrderItem orderItem = null;
		String sql = "SELECT * FROM OrderItem WHERE OrderItemID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);

			ResultSet res = ps.executeQuery();

			while (res.next()) {
				orderItem = getOrderItemFromResultSet(res);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return orderItem;
	}

	
	@Override
	public void updateOrderItem(OrderItem orderItem) {
		
		String sql = "UPDATE OrderItem SET MenuID = ?, Quantity = ?, ItemTotal = ? WHERE OrderItemID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, orderItem.getMenuID());
			ps.setInt(2, orderItem.getQuantity());
			ps.setDouble(3, orderItem.getItemTotal());
			ps.setInt(4, orderItem.getOrderItemID());

			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void deleteOrderItem(int id) {
		
		String sql = "DELETE FROM OrderItem WHERE OrderItemID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public List<OrderItem> getAllOrderItem() {
		
		List<OrderItem> list = new ArrayList<>();
		String sql = "SELECT * FROM OrderItem";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ResultSet res = ps.executeQuery();

			while (res.next()) {
				list.add(getOrderItemFromResultSet(res));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list;
		
	}

	@Override
	public List<OrderItem> getOrderItemsByOrder(int orderID) {
		
		List<OrderItem> list = new ArrayList<>();
		String sql = "SELECT * FROM OrderItem WHERE OrderID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, orderID);

			ResultSet res = ps.executeQuery();

			while (res.next()) {
				list.add(getOrderItemFromResultSet(res));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list;
		
	}

}
