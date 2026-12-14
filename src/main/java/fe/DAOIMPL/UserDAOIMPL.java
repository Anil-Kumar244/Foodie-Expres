package fe.DAOIMPL;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import fe.DAO.UserDAO;
import fe.Model.User;
import fe.Utility.DBConnection;

public class UserDAOIMPL implements UserDAO
{

	@Override
	public void addUser(User user) {
		String Insert_QUERY = "insert into user(name,email,password,phone,address,role,createdDate,lastloginDate) values(?,?,?,?,?,?,?,?)";
		try(Connection con = DBConnection.getConnection();
				
				PreparedStatement psmt = con.prepareStatement(Insert_QUERY))
		{
			psmt.setString(1,user.getName());
			psmt.setString(2,user.getEmail());
			psmt.setString(3,user.getPassword());
			psmt.setLong(4,user.getPhone());
			psmt.setString(5, user.getAddress());
			psmt.setString(6, user.getRole());
			psmt.setTimestamp(7, new Timestamp(System.currentTimeMillis()));
			psmt.setTimestamp(8, new Timestamp(System.currentTimeMillis()));
			
			psmt.executeUpdate();
			
		}
		catch(SQLException e)
		{
			e.printStackTrace();
		}
		
	}

	@Override
	public User getUser(int id) {
	
		String SELECT_QUERY = "select * from user where id = ?";
		User user = null;
		
		try(Connection con = DBConnection.getConnection();
				PreparedStatement pstmt = con.prepareStatement(SELECT_QUERY))
		{
			pstmt.setInt(1,id);
			
			ResultSet res = pstmt.executeQuery();
			while(res.next())
			{
				user = getUserFromResultSet(res);
			}
		}
		catch(SQLException e)
		{
			e.printStackTrace();
		}
		return user;
	}
	
	
	public static User getUserFromResultSet(ResultSet res) throws SQLException
	{
		User user = null;
		
		
			int id = res.getInt("id");
			String name = res.getString("name");
			String email = res.getString("email");
			String password = res.getString("password");
			long phone = res.getLong("phone");
			String address = res.getString("address");
			String role = res.getString("role");
			Timestamp createDate = res.getTimestamp("createdDate");
			Timestamp lastloginDate = res.getTimestamp("lastloginDate");
			
			user = new User(id,name,email,password,phone,address,role,createDate,lastloginDate);
			
		
		return user;
	}
	
	
	
	
	

	@Override
	public void updateUser(User user) {
		String Query = "update user set name = ?,email=?,password = ?,phone = ?,address=?,lastloginDate=? where id = ?";
		
		try(Connection con = DBConnection.getConnection();
				PreparedStatement psmt = con.prepareStatement(Query))
		{
			psmt.setString(1,user.getName());
			psmt.setString(2,user.getEmail());
			psmt.setString(3,user.getPassword());
			psmt.setString(5, user.getAddress());
			psmt.setLong(4,user.getPhone());
			psmt.setTimestamp(6, new Timestamp(System.currentTimeMillis()));
			psmt.setInt(7,user.getId());
			
			psmt.executeUpdate();
			
			
		}
		catch(SQLException e)
		{
			e.printStackTrace();
		}
		
		
	}

	@Override
	public void deleteUser(int id) {
		String deleteQuery = "delete from user where id = ?";
		
		try(Connection con = DBConnection.getConnection();
				PreparedStatement pstmt = con.prepareStatement(deleteQuery))
		{
			pstmt.setInt(1,id);
			
			int rows = pstmt.executeUpdate();
			
			if(rows > 0)
			{
				System.out.println("user deleted successfully");
			}
			else
			{
				System.out.println("No user found with this id" + id);
			}
		}
		catch(SQLException e)
		{
			e.printStackTrace();
		}
		
	}

	@Override
	public List<User> getAllUser() {
		String Select_Query = "select * from user";
		List<User> users = new ArrayList<>();
		
		try(Connection con = DBConnection.getConnection();
				Statement stmt = con.createStatement();
				ResultSet res = stmt.executeQuery(Select_Query))
		{
			while(res.next())
			{
				User user = getUserFromResultSet(res);
				users.add(user);
			}
			
		}
		catch(SQLException e)
		{
			e.printStackTrace();
		}
		return users;
	}
	
	@Override
	public User getUserByEmail(String email) {
		User user = null;
		String sql = "SELECT * FROM user WHERE Email = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, email);
			ResultSet res = ps.executeQuery();

			while (res.next()) {
				user = getUserFromResultSet(res); // your existing helper
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return user;
	}
	
	public User getUserById(int id) {
		User user = null;
		String sql = "SELECT * FROM user WHERE id = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);
			ResultSet res = ps.executeQuery();

			while (res.next()) {
				user = getUserFromResultSet(res);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return user;
	}

}