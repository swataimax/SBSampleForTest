package com.example.demo.test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.demo.DiaryRepository;

@Controller
public class TestController {
	
	@Autowired
	DiaryRepository repository;
	

	// ----- 値の受け渡し ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	// 2026/06/21
	
	@GetMapping("/delivery0")
	public String delivery0(
			Model model) {
		System.out.println("/delivery0");
		return "test/delivery0";
	}
	
	@GetMapping("/delivery/{a}/{b}")
	public String delivery(
			@PathVariable Integer a,
			@PathVariable Integer b,
			Model model) {
		System.out.println("/delivery/{a}/{b}");
		System.out.println("a=" + a);
		System.out.println("b=" + b);
		model.addAttribute("a", a + 1);
		model.addAttribute("b", b + 1);
		return "test/delivery";
	}
	
	
	
	
}
