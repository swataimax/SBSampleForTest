package com.example.demo.pattern4;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class Pattern4Controller {
	// ----- パターン４ ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	// 2026/06/18,20
	
	@Autowired
	DishRepository dishRepository;
	
	@Autowired
	KondateRepository kondateRepository;
	
	@GetMapping("/pattern4/list")
	public String imageList(Model model) {
		System.out.println("/calendar/list");
		List<KondateEntity> list = kondateRepository.findAll();
		model.addAttribute("list", list);
		System.out.println(list);
		return "pattern4/list";
	}
	
	@GetMapping("/dishList")
	public String dishList(Model model) {
		System.out.println("/dishList");
		List<DishEntity> list = dishRepository.findAll();
		model.addAttribute("list", list);
		return "pattern4/dishList";
	}
	
	@GetMapping("/dishWrite")
	public String dishWrite(Model model) {
		System.out.println("/dishWrite");
		model.addAttribute("dish", new DishEntity());
		return "pattern4/dishWrite";
	}
	
	@PostMapping("/dishInsert")
	@Transactional(readOnly = false)
	public String dishInsert(
			@ModelAttribute("dish") DishEntity dish,
			Model model) {
		System.out.println("/dishInsert");
		System.out.println(dish);
		dishRepository.saveAndFlush(dish);
		return "redirect:/dishList";
	}
	
	@GetMapping("/dishDetail/{dishid}")
	public String dishDetail(
			@PathVariable Integer dishid,
			Model model) {
		System.out.println("/dishDetail/{dishid}");
		System.out.println("dishid=" + dishid);
		Optional<DishEntity> data = dishRepository.findById(dishid);
		model.addAttribute("dish", data.get()); // Optionalから取得
		return "pattern4/dishDetail";
	}
	
	@GetMapping("/dishUpdate/{dishid}")
	public String dishUpdate(
			@PathVariable Integer dishid,
			Model model) {
		System.out.println("/dishUpdate/{dishid}");
		System.out.println("dishid=" + dishid);
		Optional<DishEntity> data = dishRepository.findById(dishid);
		DishEntity dish = data.get();
		model.addAttribute("dish", dish);
		return "pattern4/dishUpdate";
	}
	
	@GetMapping("/dishDelete/{dishid}")
	public String dishDelete(
			@PathVariable Integer dishid,
			Model model) {
		System.out.println("/dishDelete/{dishid}");
		System.out.println("dishid=" + dishid);
		Optional<DishEntity> data = dishRepository.findById(dishid);
		model.addAttribute("dish", data.get());
		return "pattern4/dishDelete";
	}
	
	@PostMapping("/dishRemove")
	@Transactional(readOnly = false)
	public String dishRemove(
			@ModelAttribute("dish") DishEntity dish) {
		System.out.println("/dishRemove");
		int dishid = dish.getDishid();
		dishRepository.deleteById(dishid);
		return "redirect:/dishList";
	}
	
	@GetMapping("/kondateList")
	public String kondateList(Model model) {
		List<KondateEntity> list = kondateRepository.findAll();
		for (KondateEntity kondate : list) {
			List<DishEntity> dishes = new ArrayList<>();
			for (Integer dishid : kondate.getDishids()) {
				dishes.add(dishRepository.findById(dishid).get());
			}
			System.out.println(dishes);
			kondate.setDishes(dishes);
			System.out.println(kondate);
		}
		model.addAttribute("list", list);
		return "pattern4/kondateList";
	}

	@GetMapping("/kondateWrite")
	public String kondateWrite(Model model) {
		System.out.println("/kondateWrite");
		model.addAttribute("kondate", new KondateEntity());
		return "pattern4/kondateWrite";
	}
	
	@PostMapping("/kondateInsert")
	@Transactional(readOnly = false)
	public String kondateInsert(
			@ModelAttribute("kondate") KondateEntity kondate,
			Model model) {
		System.out.println("/kondateInsert");
		System.out.println(kondate);
		if (kondate.getKondateid() == null) {
			List<Integer> list = List.of();
			kondate.setDishids(list);
		}
		kondateRepository.saveAndFlush(kondate);
		return "redirect:/kondateList";
	}
	
	@GetMapping("/kondateDetail/{kondateid}")
	public String kondateDetail(
			@PathVariable Integer kondateid,
			Model model) {
		System.out.println("/kondateDetail/{kondateid}");
		System.out.println("kondateid=" + kondateid);
		Optional<KondateEntity> data = kondateRepository.findById(kondateid);
		KondateEntity kondate = data.get();
		model.addAttribute("kondate", kondate);
		List<Integer> dishids = kondate.getDishids();
		System.out.println("dishids=" + dishids);
//		List<DishEntity> list = dishRepository.findByDishidIn(dishids);
		// dishidsの順に表示するようにする
		List<DishEntity> list = new ArrayList<>();
		if (dishids != null) {
			for (Integer dishid : dishids) {
				Optional<DishEntity> data2 = dishRepository.findById(dishid);
				DishEntity dish = data2.get();
				list.add(dish);
			}
		}
		System.out.println(list);
		model.addAttribute("list", list);
		return "pattern4/kondateDetail";
	}
	
	@GetMapping("/kondateUpdate/{kondateid}")
	public String kondateUpdate(
			@PathVariable Integer kondateid,
			Model model) {
		System.out.println("/kondateUpdate/{kondateid}");
		System.out.println("kondateid=" + kondateid);
		Optional<KondateEntity> data = kondateRepository.findById(kondateid);
		KondateEntity kondate = data.get();
		model.addAttribute("kondate", kondate);
		List<Integer> dishids = kondate.getDishids();
		System.out.println("dishids=" + dishids);
//		List<DishEntity> list = dishRepository.findByDishidIn(dishids);
		// dishidsの順に表示するようにする
		List<DishEntity> list = new ArrayList<>();
		if (dishids != null) {
			for (Integer dishid : dishids) {
				Optional<DishEntity> data2 = dishRepository.findById(dishid);
				DishEntity dish = data2.get();
				list.add(dish);
			}
		}
		System.out.println(list);
		model.addAttribute("list", list);
		return "pattern4/kondateUpdate";
	}
	
	@GetMapping("/kondateDelete/{kondateid}")
	public String kondateDelete(
			@PathVariable Integer kondateid,
			Model model) {
		System.out.println("/deleteKondate/{kondateid}");
		System.out.println("kondateid=" + kondateid);
		Optional<KondateEntity> data = kondateRepository.findById(kondateid);
		model.addAttribute("kondate", data.get());
		return "pattern4/kondateDelete";
	}
	
	@PostMapping("/kondateRemove")
	@Transactional(readOnly = false)
	public String kondateRemove(
			@ModelAttribute("kondate") KondateEntity kondate) {
		System.out.println("/kondateRemove");
		int kondateid = kondate.getKondateid();
		kondateRepository.deleteById(kondateid);
		return "redirect:/kondateList";
	}
	
	@GetMapping("/dishSelect/{kondateid}")
	public String dishSelect(
			@PathVariable Integer kondateid,
			Model model) {
		System.out.println("/selectDish/{kondateid}");
		System.out.println("kondateid=" + kondateid);
		model.addAttribute("kondateid", kondateid);
		List<DishEntity> list = dishRepository.findAll();
		model.addAttribute("list", list);
		return "pattern4/dishList";  
	}
	
	@GetMapping("/dishAdd/{dishid}/{kondateid}")
	@Transactional(readOnly = false)
	public String dishAdd(
			@PathVariable Integer dishid,
			@PathVariable Integer kondateid,
			Model model) {
		System.out.println("/dishAdd/{dishid}/{kondateid}");
		System.out.println("dishid=" + dishid);
		System.out.println("kondateid=" + kondateid);
		Optional<KondateEntity> data = kondateRepository.findById(kondateid);
		KondateEntity kondate = data.get();
		List<Integer> dishids = kondate.getDishids();
		System.out.println(dishids);
		if (!dishids.contains(dishid)) {
			dishids.add(dishid);
		}
		System.out.println(dishids);
		kondate.setDishids(dishids);
		kondateRepository.saveAndFlush(kondate);
//		List<DishEntity> list = dishRepository.findByDishidIn(dishids);
//		model.addAttribute("kondate", kondate);
//		System.out.println(list);
//		model.addAttribute("list", list);
//		return "kondateUpdate";
		return "redirect:/kondateUpdate/" + kondateid;
	}
	
	@GetMapping("/dishCancel/{dishid}/{kondateid}")
	@Transactional(readOnly = false)
	public String dishCancel(
			@PathVariable Integer dishid,
			@PathVariable Integer kondateid,
			Model model) {
		System.out.println("/cancelDish/{dishid}/{kondateid}");
		System.out.println("dishid=" + dishid);
		System.out.println("kondateid=" + kondateid);
		Optional<KondateEntity> data = kondateRepository.findById(kondateid);
		KondateEntity kondate = data.get();
		List<Integer> dishids = kondate.getDishids();
		System.out.println(dishids);
		if (dishids.contains(dishid)) {
			dishids.remove(dishid);
		}
		System.out.println(dishids);
		kondate.setDishids(dishids);
		kondateRepository.saveAndFlush(kondate);
//		List<DishEntity> list = dishRepository.findByDishidIn(dishids);
//		model.addAttribute("kondate", kondate);
//		System.out.println(list);
//		model.addAttribute("list", list);
//		return "kondateUpdate";  
		return "redirect:/kondateUpdate/" + kondateid;
	}
	
	// ----- カレンダー表示 ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	
//	カレンダー表示
//	https://qiita.com/ktr0203ozeken/items/a68de6be6442f60e2737
//	https://mr-hamasan.com/homemade-mogumogu-4/
	
	// 2026/06/16
	@GetMapping("/pattern4/calendar")
	public String calendar(
			@RequestParam(value = "year", required = false) Integer year,
			@RequestParam(value = "month", required = false) Integer month,
			Model model) {
		System.out.println("/calendar/calendar");
		
//		Integer year = 2026;
//		Integer month = 6;
		
		//nullの場合は,今日の年月を取得
		LocalDate today = LocalDate.now();
		int currentYear = (year != null) ? year : today.getYear();
		int currentMonth = (month != null) ? month : today.getMonthValue();
		System.out.println("currentYear=" + currentYear);
		System.out.println("currentMonth=" + currentMonth);
		
		/**  前月・次月計算用 */
		//指定された年月の初日を取得
		LocalDate firstDay = LocalDate.of(currentYear, currentMonth, 1);
		LocalDate lastDay = firstDay.plusMonths(1).minusDays(1);
		System.out.println("firstDay=" + firstDay);
		System.out.println("lastDay=" + lastDay);
		
		//指定された年月の前月・次月を取得
		LocalDate prevMonth = firstDay.minusMonths(1);
		LocalDate nextMonth = firstDay.plusMonths(1);
		
		//指定された年月のデータを取得
		List<KondateEntity> list = kondateRepository.findByDateBetween(firstDay, lastDay);
		for (KondateEntity kondate : list) {
			List<DishEntity> dishes = new ArrayList<>();
			for (Integer dishid : kondate.getDishids()) {
				dishes.add(dishRepository.findById(dishid).get());
			}
			System.out.println(dishes);
			kondate.setDishes(dishes);
			System.out.println(kondate);
		}
		System.out.println(list);
		
		//月初めの曜日を取得し、日曜始まりへと変換
		int firstDayOfWeek = firstDay.getDayOfWeek().getValue();
		firstDayOfWeek = (firstDayOfWeek == 7) ? 0 : firstDayOfWeek;
		System.out.println("firstDayOfWeek=" + firstDayOfWeek);
		//その月が何日あるか計算
		int daysInMonth = firstDay.lengthOfMonth();
		System.out.println("daysInMonth=" + daysInMonth);
		
		model.addAttribute("year", currentYear);
		model.addAttribute("month", currentMonth);
		model.addAttribute("list", list);
		model.addAttribute("firstDayOfWeek", firstDayOfWeek);
		model.addAttribute("daysInMonth", daysInMonth);
		// 前月・次月の年月を渡す
		model.addAttribute("prevYear", prevMonth.getYear());
		model.addAttribute("prevMonth", prevMonth.getMonthValue());
		model.addAttribute("nextYear", nextMonth.getYear());
		model.addAttribute("nextMonth", nextMonth.getMonthValue());
		
		return "pattern4/calendar";
	
	}
	
	@GetMapping("/pattern4/sampledata")
	public String sampledata(Model model) {
		System.out.println("/pattern4/sampledata");
		
		DishEntity d1 = new DishEntity("鮭のムニエル", "主菜");
		DishEntity d2 = new DishEntity("味噌汁", "汁物");
		DishEntity d3 = new DishEntity("お浸し", "副菜");
		DishEntity d4 = new DishEntity("冷奴", "副菜");
		DishEntity d5 = new DishEntity("カレーライス", "主食");
		DishEntity d6 = new DishEntity("ラーメン", "主食");
		DishEntity d7 = new DishEntity("中華丼", "主食");
		DishEntity d8 = new DishEntity("牛丼", "主食");
		DishEntity d9 = new DishEntity("餃子", "副菜");
		DishEntity d10 = new DishEntity("中華スープ", "汁物");
		
		dishRepository.saveAndFlush(d1);
		dishRepository.saveAndFlush(d2);
		dishRepository.saveAndFlush(d3);
		dishRepository.saveAndFlush(d4);
		dishRepository.saveAndFlush(d5);
		dishRepository.saveAndFlush(d6);
		dishRepository.saveAndFlush(d7);
		dishRepository.saveAndFlush(d8);
		dishRepository.saveAndFlush(d9);
		dishRepository.saveAndFlush(d10);
		
		for (int i = 1; i <= 10; i++) {
			LocalDate ld = LocalDate.of(2026, 12, i);
			KondateEntity k = new KondateEntity(ld, ld.toString() + " memo");
			kondateRepository.saveAndFlush(k);
		}
		
		return "redirect:/pattern4/list";
	}
	
}
