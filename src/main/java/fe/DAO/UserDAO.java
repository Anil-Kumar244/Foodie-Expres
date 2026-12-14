package fe.DAO;

import java.util.List;

import fe.Model.User;

public interface UserDAO {
	
	void addUser(User user);
	User getUser(int id);
	void updateUser(User user);
	void deleteUser(int id);
	List<User> getAllUser();
	User getUserByEmail(String email);
	User getUserById(int id);
	
	
	

}
