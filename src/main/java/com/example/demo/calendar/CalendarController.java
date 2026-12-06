package com.example.demo.calendar;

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
public class CalendarController {
	// ----- パターン４ ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	// 2026/06/18,20
	
	@Autowired
	DishRepository dishRepository;
	
	@Autowired
	KondateRepository kondateRepository;
	
	@GetMapping("/calendar/list")
	public String imageList(Model model) {
		System.out.println("/calendar/list");
		List<KondateEntity> list = kondateRepository.findAll();
		model.addAttribute("list", list);
		System.out.println(list);
		return "calendar/list";
	}
	
	@GetMapping("/dishList")
	public String dishList(Model model) {
		System.out.println("/dishList");
		List<DishEntity> list = dishRepository.findAll();
		model.addAttribute("list", list);
		return "calendar/dishList";
	}
	
	@GetMapping("/dishWrite")
	public String dishWrite(Model model) {
		System.out.println("/dishWrite");
		model.addAttribute("dish", new DishEntity());
		return "calendar/dishWrite";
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
		return "calendar/dishDetail";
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
		return "calendar/dishUpdate";
	}
	
	@GetMapping("/dishDelete/{dishid}")
	public String dishDelete(
			@PathVariable Integer dishid,
			Model model) {
		System.out.println("/dishDelete/{dishid}");
		System.out.println("dishid=" + dishid);
		Optional<DishEntity> data = dishRepository.findById(dishid);
		model.addAttribute("dish", data.get());
		return "calendar/dishDelete";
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
		model.addAttribute("list", list);
		return "calendar/kondateList";
	}

	@GetMapping("/kondateWrite")
	public String kondateWrite(Model model) {
		System.out.println("/kondateWrite");
		model.addAttribute("kondate", new KondateEntity());
		return "calendar/kondateWrite";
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
		return "calendar/kondateDetail";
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
		return "calendar/kondateUpdate";
	}
	
	@GetMapping("/kondateDelete/{kondateid}")
	public String kondateDelete(
			@PathVariable Integer kondateid,
			Model model) {
		System.out.println("/deleteKondate/{kondateid}");
		System.out.println("kondateid=" + kondateid);
		Optional<KondateEntity> data = kondateRepository.findById(kondateid);
		model.addAttribute("kondate", data.get());
		return "calendar/kondateDelete";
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
		return "calendar/dishList";  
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
	@GetMapping("/calendar/calendar")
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
		
		//指定された年月の家計簿を取得
		List<KondateEntity> list = kondateRepository.findByDateBetween(firstDay, lastDay);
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
		
		return "calendar/calendar";
	
	}
	
	
}
