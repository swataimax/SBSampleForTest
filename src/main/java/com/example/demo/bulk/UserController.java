package com.example.demo.bulk;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class UserController {
	
	@Autowired
	UserRepository userRepository;
	
	@GetMapping("/bulk/manage")
	public String manage(Model model) {
		System.out.println("/bulk/manage");
		List<UserEntity> users = userRepository.findAll();
		model.addAttribute("users", users);
		return "bulk/manage";
	}
	
	@GetMapping("/bulk/sampledata")
	public String bulksampledata(Model model) {
		System.out.println("/bulk/manage");
		
		String[] userNames = {"管理者", "山田太郎", "佐藤花子", "田中次郎", "鈴木三郎"};
		String[] userRolls = {"管理者", "一般ユーザ", "一般ユーザ", "一般ユーザ", "一般ユーザ"};
		String[] departments = {"管理部", "管理部", "経理部", "企画部", "企画部"};
		List<List<String>> userSkills = List.of(
				List.of("Java", "JavaScript", "SQL", "HTML/CSS"),
				List.of("Java"),
				List.of("Java", "JavaScript"),
				List.of("Java", "JavaScript", "SQL"),
				List.of("Java", "JavaScript", "SQL", "HTML/CSS"),
				List.of("SQL", "HTML/CSS")
				);
		List<List<String>> userQualifications = List.of(
				List.of("ITパスポート", "基本情報技術者", "応用情報技術者"),
				List.of("ITパスポート"),
				List.of("ITパスポート", "基本情報技術者"),
				List.of("ITパスポート", "基本情報技術者", "応用情報技術者"),
				List.of("基本情報技術者", "応用情報技術者"),
				List.of("応用情報技術者")
				);
		for (int i = 0; i < userNames.length; i++) {
			System.out.println("i=" + i);
			UserEntity user = new UserEntity();
			user.setName(userNames[i]);
			user.setRoll(userRolls[i]);
			user.setDepartment(departments[i]);
			user.setSkills(userSkills.get(i));
			user.setQualifications(userQualifications.get(i));
			System.out.println(user);
			userRepository.saveAndFlush(user);
		}
		List<UserEntity> users = userRepository.findAll();
		model.addAttribute("users", users);
		return "redirect:/bulk/manage";
	}
	
	@GetMapping("/bulk/enroll")
	public String enroll(Model model) {
		System.out.println("/enroll");
		UserEntity user = new UserEntity();
		user.setRoll("一般ユーザ");
		model.addAttribute("user", user);
		return "bulk/enroll";
	}
	
	@PostMapping("/bulk/enrollUser")
	@Transactional(readOnly = false)
	public String enrollUser(
			@ModelAttribute @Validated UserEntity user,
			BindingResult result, 
			Model model) {
		System.out.println("/bulk/enrollUser");
		System.out.println(user);
		
		if (result.hasErrors()) {
			if (user.getId() == null) {
				return "bulk/enroll";
			} else {
				return "bulk/reenroll";
			}
		}
		userRepository.saveAndFlush(user);
		return "redirect:/bulk/manage";
	}
	
	@GetMapping("/bulk/reenroll/{id}")
	public String reenroll(
			@PathVariable Integer id, Model model) {
		System.out.println("/bulk/reenroll/{id}");
		System.out.println("id=" + id);
		Optional<UserEntity> data = userRepository.findById(id);
		model.addAttribute("user", data.get());
		return "bulk/reenroll";
	}
	
	@GetMapping("/bulk/expel/{id}")
	public String expel(@PathVariable Integer id, Model model) {
		System.out.println("/bulk/expel/{id}");
		Optional<UserEntity> data = userRepository.findById(id);
		model.addAttribute("user", data.get());
		return "bulk/expel";
	}
	
	@PostMapping("/bulk/expelUser")
	@Transactional(readOnly = false)
	public String expelUser(
			@ModelAttribute UserEntity user) {
		System.out.println("/bulk/expelUser");
		int id = user.getId();
		System.out.println("id=" + id);
		userRepository.deleteById(id);
		return "redirect:/bulk/manage";
	}
	
	@GetMapping("/bulk/reenrollAll")
	public String reenrollAll(Model model) {
		System.out.println("/bulk/reenrollAll");
		List<UserEntity> users = userRepository.findAll();
		System.out.println(users);
		UsersForm usersForm = new UsersForm();
		usersForm.setUsers(users);
		System.out.println(usersForm);
		model.addAttribute("usersForm", usersForm);
		return "bulk/reenrollAll";
	}
	
	@PostMapping("/bulk/reenrollAllUsers")
	@Transactional(readOnly = false)
	public String reenrollAllUsers(
			@ModelAttribute UsersForm usersForm,
			Model model) {
		System.out.println("/reenrollAllUsers");
		System.out.println(usersForm);
		List<UserEntity> users = usersForm.getUsers();
		for (UserEntity user : users) {
			System.out.println(user);
			userRepository.saveAndFlush(user);
		}
		return "redirect:/bulk/manage";
	}
	
	@GetMapping("/bulk/expelAll")
	public String expelAll(Model model) {
		System.out.println("/bulk/expelAll");
		List<UserEntity> users = userRepository.findAll();
		System.out.println(users);
		UsersForm usersForm = new UsersForm();
		usersForm.setUsers(users);
		System.out.println(usersForm);
		model.addAttribute("usersForm", usersForm);
		return "bulk/expelAll";
	}
	
	@PostMapping("/bulk/expelAllUsers")
	@Transactional(readOnly = false)
	public String expelAllUsers(
			@RequestParam(required=false) List<Integer> deleteIds,
			Model model) {
		System.out.println("/expelAllUsers");
		System.out.println("deleteIds=" + deleteIds);
		if (deleteIds != null) {
			for (Integer id : deleteIds) {
				userRepository.deleteById(id);
			}
		}
		return "redirect:/bulk/manage";
	}
	
	@GetMapping("/bulk/manageAll")
	public String manageAll(Model model) {
		System.out.println("/bulk/manageAll");
		
		// 既存ユーザ
		List<UserEntity> users = userRepository.findAll();
		System.out.println(users);
		
		// 新規登録ユーザ追加
		int newUsersNum = 3;
		for (int i = 0; i < newUsersNum; i++) {
			UserEntity newUser = new UserEntity();
			newUser.setRoll("一般ユーザ");
			users.add(newUser);
		}
		UsersForm usersForm = new UsersForm();
		usersForm.setUsers(users);
		System.out.println(usersForm);
		model.addAttribute("usersForm", usersForm);
		return "bulk/manageAll";
	}
	
	@PostMapping("/bulk/manageAllUsers")
	@Transactional(readOnly = false)
	public String manageAllUsers(
			@ModelAttribute UsersForm usersForm,
			@RequestParam(required=false) List<Integer> deleteIds,
			Model model) {
		System.out.println("/manageAllUsers");
		System.out.println(usersForm);
		List<UserEntity> users = usersForm.getUsers();
		for (UserEntity user : users) {
			System.out.println(user);
			if (user.getId() != null) {		// 既存ユーザ
				userRepository.saveAndFlush(user);
			} else {						// 新規登録ユーザ
				if (user.getName().trim().length() > 0) {
					userRepository.saveAndFlush(user);
				}
			}
		}
		// 削除
		System.out.println("deleteIds=" + deleteIds);
		if (deleteIds != null) {
			for (Integer id : deleteIds) {
				userRepository.deleteById(id);
			}
		}
		return "redirect:/bulk/manage";
	}
	
}
