package com.example.demo;

import java.time.LocalDate;
import java.util.ArrayList;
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
public class DiaryController {
	
	@Autowired
	DiaryRepository repository;
	
	
	@GetMapping("/top")
	public String top(Model model) {
		System.out.println("/top");
		List<DiaryEntity> list = repository.findAll();
		model.addAttribute("list", list);
		model.addAttribute("keyword", "");	// 2026/10/26 検索欄の初期値追加
		return "top";
	}
	
	@GetMapping("/sampledata")
	@Transactional(readOnly = false)
	public String sampledata(Model model) {
		System.out.println("/sampledata");
		for (int i = 0; i < 10; i++) {
			LocalDate ld = LocalDate.of(2026, 1, i + 1);
			System.out.println(ld);
			String[] categories = {"個人", "仕事", "趣味", "その他"};
			String[] types = {"メモ", "記録", "temp", "要保存"};
			int index = i % 4;
			List<String> typelist = new ArrayList<>();
			for (int j = 0; j <= index; j++) {
				typelist.add(types[j]);
			}
			DiaryEntity entity = new DiaryEntity(
					ld,
					"title_" + (i + 1),
					"memo_" + (i + 1),
					categories[index],
					typelist);
			System.out.println(entity);
			repository.saveAndFlush(entity);
		}
		return "redirect:/list";
	}
	
	@GetMapping("/list")
	public String list(Model model) {
		System.out.println("/list");
		List<DiaryEntity> list = repository.findAll();
		model.addAttribute("list", list);
		model.addAttribute("keyword", "");	// 2026/10/26 検索欄の初期値追加
		return "list";
	}
	
	@GetMapping("/write")
	public String write(Model model) {
		System.out.println("/write");
//		model.addAttribute("form", new DiaryEntity());
		DiaryEntity entity = new DiaryEntity();
		model.addAttribute("form", entity);
		System.out.println(entity);
		// DiaryEntity(id=null, date=null, title=null, memo=null, category=null, type=null, ids=null, filename=null)
		// DBに登録するまでIDはふられない
		return "write";
	}
	
	@PostMapping("/insert")
	@Transactional(readOnly = false)
	public String insert(
			@ModelAttribute("form") @Validated DiaryEntity entity,
			BindingResult result, 
			Model model) {
		System.out.println("/insert");
		System.out.println(entity);
		
		if (result.hasErrors()) {
			if (entity.getId() == null) { // IDが未設定の場合
				return "write";
			} else { // IDが設定されている場合
				return "update";
			}
		}
		
		repository.saveAndFlush(entity);
		
//		return "redirect:/top";
		return "redirect:/list";
	}
	
	@GetMapping("/detail/{id}")
	public String detail(@PathVariable Integer id, Model model) {
		System.out.println("/detail/{id}");
		System.out.println("id=" + id);
		Optional<DiaryEntity> data = repository.findById(id);
		model.addAttribute("form", data.get()); // Optionalから取得
		return "detail";
	}
	
	@GetMapping("/update/{id}")
	public String update(
			@PathVariable Integer id, Model model) {
		System.out.println("/update/{id}");
		System.out.println("id=" + id);
		Optional<DiaryEntity> data = repository.findById(id);
		model.addAttribute("form", data.get());
		return "update";  
	}
	
	@GetMapping("/delete/{id}")
	public String delete(@PathVariable Integer id, Model model) {
		System.out.println("/delete/{id}");
		Optional<DiaryEntity> data = repository.findById(id);
		model.addAttribute("form", data.get());
		return "delete";  
	}
	
	@PostMapping("/remove")
	@Transactional(readOnly = false)
	public String remove(
			@ModelAttribute("form") DiaryEntity entity) {
		System.out.println("/remove");
		int id = entity.getId();
		System.out.println("id=" + id);
		repository.deleteById(id);
//		return "redirect:/top";
		return "redirect:/list";
	}
	
	@GetMapping("/search")
	public String search(
			@RequestParam("keyword") String key, Model model) {
		System.out.println("/search");
		System.out.println("keyword=" + key);
		List<DiaryEntity> list = repository.findByTitleLike("%" + key + "%");
		model.addAttribute("list", list);
		model.addAttribute("keyword", key);	// 2026/10/26 検索欄の初期値追加
		return "list";
	}
	
	
	
	
	
	
}


/*
 * 
 * http://localhost:8080/top
 * 
 * http://localhost:8080/h2-console
 * 
 */
	
