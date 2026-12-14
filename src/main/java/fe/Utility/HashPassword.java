package fe.Utility;

import org.mindrot.jbcrypt.BCrypt;

public class HashPassword {
	public static void main(String[] args) {
		System.out.println(BCrypt.hashpw("ChooseANewPassword1", BCrypt.gensalt()));
	}
}