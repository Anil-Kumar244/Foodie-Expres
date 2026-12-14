package fe.DAOIMPL;

import java.sql.Connection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;
import fe.Model.OrderItem;

import fe.DAO.OrderDAO;
import fe.Model.Order;
import fe.Utility.DBConnection;

public class OrderDAOIMPL implements OrderDAO
{

	
	
	private Order getOrderFromResultSet(ResultSet res) throws SQLException {
		Order order = new Order(
				res.getInt("OrderID"),
				res.getInt("UserID"),
				res.getInt("RestaurantID"),
				res.getTimestamp("OrderDate"),
				res.getDouble("TotalAmount"),
				res.getString("Status"),
				res.getString("PaymentMethod"));
		order.setDeliveryAgentID(res.getInt("DeliveryAgentID")); // a NULL column is read as 0
		return order;
	}
	
	
	@Override
	public int addOrder(Order order) {
		
		int generatedID = 0;
		// OrderID and OrderDate are not inserted: MySQL creates both
		String sql = "INSERT INTO OrderTable (UserID, RestaurantID, TotalAmount, Status, PaymentMethod) "
				+ "VALUES (?, ?, ?, ?, ?)";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setInt(1, order.getUserID());
			ps.setInt(2, order.getRestaurantID());
			ps.setDouble(3, order.getTotalAmount());
			ps.setString(4, order.getStatus());
			ps.setString(5, order.getPaymentMethod());

			ps.executeUpdate();

			ResultSet keys = ps.getGeneratedKeys();
			if (keys.next()) {
				generatedID = keys.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return generatedID;
		
	}

	@Override
	public Order getOrder(int id) {
		
		Order order = null;
		String sql = "SELECT * FROM OrderTable WHERE OrderID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);

			ResultSet res = ps.executeQuery();

			while (res.next()) {
				order = getOrderFromResultSet(res);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return order;
	}

	@Override
	public void updateOrder(Order order) {
		
		String sql = "UPDATE OrderTable SET TotalAmount = ?, Status = ?, PaymentMethod = ? WHERE OrderID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setDouble(1, order.getTotalAmount());
			ps.setString(2, order.getStatus());
			ps.setString(3, order.getPaymentMethod());
			ps.setInt(4, order.getOrderID()); 

			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void deleteOrder(int id) {
		
		String sql = "DELETE FROM OrderTable WHERE OrderID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public List<Order> getAllOrder() {
		
		List<Order> list = new ArrayList<>();
		String sql = "SELECT * FROM OrderTable";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ResultSet res = ps.executeQuery();

			while (res.next()) {
				list.add(getOrderFromResultSet(res));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list;
		
	}

	@Override
	public List<Order> getOrdersByUser(int userID) {
		
		List<Order> list = new ArrayList<>();
		String sql = "SELECT * FROM OrderTable WHERE UserID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, userID);

			ResultSet res = ps.executeQuery();

			while (res.next()) {
				list.add(getOrderFromResultSet(res));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list;
	}
	
	// an agent takes an order that is ready (PREPARING) and has no agent yet
	public boolean assignAgent(int orderId, int agentId) {
		String sql = "UPDATE OrderTable SET Status = 'OUT_FOR_DELIVERY', DeliveryAgentID = ? "
				+ "WHERE OrderID = ? AND Status = 'PREPARING' AND DeliveryAgentID IS NULL";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, agentId);
			ps.setInt(2, orderId);
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	// only the agent who took the order can mark it delivered
	public boolean markDelivered(int orderId, int agentId) {
		String sql = "UPDATE OrderTable SET Status = 'DELIVERED' "
				+ "WHERE OrderID = ? AND DeliveryAgentID = ? AND Status = 'OUT_FOR_DELIVERY'";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, orderId);
			ps.setInt(2, agentId);
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}
	// an agent gives an order back, so another agent can take it
	public boolean releaseOrder(int orderId, int agentId) {
		String sql = "UPDATE OrderTable SET Status = 'PREPARING', DeliveryAgentID = NULL "
				+ "WHERE OrderID = ? AND DeliveryAgentID = ? AND Status = 'OUT_FOR_DELIVERY'";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, orderId);
			ps.setInt(2, agentId);
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}
	// saves the order and all its items in ONE transaction:
	// either everything is saved, or nothing is. Returns the new order id, or 0 on failure.
	public int placeOrder(Order order, List<OrderItem> items) {

		String orderSql = "INSERT INTO OrderTable (UserID, RestaurantID, TotalAmount, Status, PaymentMethod) "
				+ "VALUES (?, ?, ?, ?, ?)";
		String itemSql = "INSERT INTO OrderItem (OrderID, MenuID, Quantity, ItemTotal) VALUES (?, ?, ?, ?)";

		Connection con = null;
		try {
			con = DBConnection.getConnection();
			if (con == null) {
				return 0;
			}
			con.setAutoCommit(false);            // start the transaction

			int orderId;
			try (PreparedStatement ps = con.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
				ps.setInt(1, order.getUserID());
				ps.setInt(2, order.getRestaurantID());
				ps.setDouble(3, order.getTotalAmount());
				ps.setString(4, order.getStatus());
				ps.setString(5, order.getPaymentMethod());
				ps.executeUpdate();

				try (ResultSet keys = ps.getGeneratedKeys()) {
					if (!keys.next()) {
						throw new SQLException("No order id was returned");
					}
					orderId = keys.getInt(1);
				}
			}

			try (PreparedStatement ps = con.prepareStatement(itemSql)) {
				for (OrderItem item : items) {
					ps.setInt(1, orderId);
					ps.setInt(2, item.getMenuID());
					ps.setInt(3, item.getQuantity());
					ps.setDouble(4, item.getItemTotal());
					ps.addBatch();
				}
				ps.executeBatch();
			}

			con.commit();                        // everything worked: save it all
			return orderId;

		} catch (SQLException e) {
			e.printStackTrace();
			if (con != null) {
				try {
					con.rollback();              // something failed: undo everything
				} catch (SQLException ex) {
					ex.printStackTrace();
				}
			}
			return 0;

		} finally {
			if (con != null) {
				try {
					con.setAutoCommit(true);
					con.close();
				} catch (SQLException ex) {
					ex.printStackTrace();
				}
			}
		}
	}

}
