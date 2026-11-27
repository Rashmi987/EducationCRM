package in.sp.main.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import in.sp.main.entities.User;
import in.sp.main.repositories.UserRepository;

@Service
public class UserService 
{
	@Autowired
	private UserRepository userRepo;
	
	public void registerUserService(User user)
	{
		userRepo.save(user);
	}
	
	public boolean loginUserService(String email, String password)
	{
		User user = userRepo.findByEmail(email);
		
		if(user != null)
		{
			return password.equals(user.getPassword());
		}
		
		return false;
	}
}
