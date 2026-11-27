package in.sp.main.controllers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.support.SessionStatus;

import in.sp.main.dto.PurchasedCourse;
import in.sp.main.entities.Course;
import in.sp.main.entities.User;
import in.sp.main.repositories.OrdersRepository;
import in.sp.main.repositories.UserRepository;
import in.sp.main.service.CourseService;
import in.sp.main.service.UserService;
import jakarta.validation.Valid;

@Controller
@SessionAttributes("SessionUser")
public class UserController {

	@Autowired
	private UserService userService;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private CourseService courseService;

	@GetMapping({ "/", "/index" })
	public String openIndexPage(Model model) {
		List<Course> coursesList = courseService.getAllCourseDetails();
		model.addAttribute("courseList", coursesList);
		return "index";
	}

//---------------------Register starts--------------------------

	@GetMapping("/register")
	public String OpenRegisterPage(Model model) {
		model.addAttribute("user", new User());
		return "register";
	}

	@PostMapping("/regForm")
	public String handleRegForm(@Valid @ModelAttribute("user") User user, BindingResult result, Model model) 
	{
		if(result.hasErrors())
		{
			return "register";
		}
		else
		{
			try 
			{
				userService.registerUserService(user);
				
				model.addAttribute("successMsg", "Registered Successful...");
				return "register";
			} 
			catch (Exception e) 
			{
				e.printStackTrace();
				
				model.addAttribute("errorMsg", "Registration failed...");
				return "error";
			}
		}
	}

//---------------------Register finished--------------------------

//---------------------Login starts--------------------------

	@GetMapping("/login")
	public String openLoginPage(Model model) {
		model.addAttribute("user", new User());
		return "login";
	}

	@PostMapping("/loginForm")
	public String handleLoginForm(@ModelAttribute("user") User user, Model model) {
		boolean isAuthenticated = userService.loginUserService(user.getEmail(), user.getPassword());

		if (isAuthenticated) {
			User authenticatedUser = userRepository.findByEmail(user.getEmail());
			model.addAttribute("SessionUser", authenticatedUser);
			return "user-profile";
		} else {
			model.addAttribute("errorMsg", "Incorrect email or password..");
			return "login";
		}
	}

//---------------------Login finished--------------------------

	@GetMapping("/logout")
	public String logout(SessionStatus sessionStatus)
	{
		sessionStatus.setComplete();
		return "login";
	}
	
	@GetMapping("/userProfile")
	public String openUserPofile()
	{
		return "user-profile";
	}
	
	@Autowired
	private OrdersRepository ordersRepository;
	
	@GetMapping("/myCourses")
	public String myCoursesPage(@ModelAttribute("SessionUser") User SessionUser, Model model)
	{
		List<Object[]> pcDbList = ordersRepository.findPurchasedCourseByEmail(SessionUser.getEmail());
		
		List<PurchasedCourse> purchasedCourseList = new ArrayList<>();
		
		for(Object[] course : pcDbList)
		{
			PurchasedCourse purchasedCourse = new PurchasedCourse();
			
			purchasedCourse.setPurchasedOn((String)course[0]);
			purchasedCourse.setDescription((String)course[1]);
			purchasedCourse.setImageUrl((String)course[2]);
			purchasedCourse.setCourseName((String)course[3]);
			purchasedCourse.setUpdatedOn((String)course[4]);
			
			purchasedCourseList.add(purchasedCourse);
		}
		
		model.addAttribute("purchasedCourseList", purchasedCourseList);
		
		return "my-courses";
	}
}
