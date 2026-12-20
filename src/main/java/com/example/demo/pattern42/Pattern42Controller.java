package com.example.demo.pattern42;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class Pattern42Controller {
	@Autowired
	PlanRepository planRepository;
	
	@Autowired
	BookRepository bookRepository;
	
// ---------- ---------- ---------- ---------- ---------- ----------
// plan
	
//	2025/12/17am
	@GetMapping("/indexPlan")
	public ModelAndView indexPlan(ModelAndView mv) {
		System.out.println("indexPlan");
		
		List<Plan> plans = planRepository.findAll();
		System.out.println(plans);
		
		// 2025/12/22
		for (Plan plan : plans) {
			System.out.println(plan);
			System.out.println(plan.getBookIdsString());
			if (plan.getBookIdsString() != null && !"[]".equals(plan.getBookIdsString())) {
				List<String> temp = Arrays.asList(
						plan.getBookIdsString().replace("[","").replace("]", "").split(", "));
				System.out.println(temp);
				List<Book> books = new ArrayList<>();
				for (String idString : temp) {
					System.out.println(idString);
					Integer bookid = Integer.parseInt(idString);
					Optional<Book> bookOpt = bookRepository.findById(bookid);
					Book book = bookOpt.get();
					books.add(book);
				}
				plan.setBooks(books);
			} else {
				plan.setBooks(null);
			}
		}
		System.out.println(plans);
		mv.addObject("plans", plans);
		
		mv.setViewName("pattern42/indexPlan");
//		mv.setViewName("test");
		return mv;
	}
	
//	2025/12/24am
	@GetMapping("/indexPlanCalendar/{yyyy}/{mm}")
	public ModelAndView indexPlanCalendar(
			@PathVariable String yyyy,
			@PathVariable String mm,
			ModelAndView mv) {
		System.out.println("indexPlanCalendar");
		System.out.println(yyyy);
		System.out.println(mm);
		
//		// /indexPlanCalendar/0000/00の場合は、今日の年月をセット
		if ("0000".equals(yyyy) && "00".equals(mm)) {
			Calendar cal = Calendar.getInstance();
			yyyy = to4keta(cal.get(Calendar.YEAR));
			mm = to2keta(cal.get(Calendar.MONTH)+1);
		}
		System.out.println(yyyy);
		System.out.println(mm);
		
		// 年・月を指定して、カレンダー計算
		Integer y = Integer.parseInt(yyyy);
		Integer m = Integer.parseInt(mm);
		System.out.println(y);
		System.out.println(m);
		Calendar calStart = toCalendar(y, m, 1);
		Calendar calEnd = toCalendar(y, m+1, 1);
		calEnd.add(Calendar.DAY_OF_MONTH, -1);
//		System.out.println(new Date(calStart.getTimeInMillis()));
//		System.out.println(new Date(calEnd.getTimeInMillis()));
		
		Integer d1 = calStart.get(Calendar.DAY_OF_WEEK);
		Integer d2 = calEnd.get(Calendar.DAY_OF_WEEK);
//		System.out.println(d1);
//		System.out.println(d2);
		List<Calendar> cals = new ArrayList<>();
		// 前月分
		for (int i = 1; i < d1; i++) {
//			System.out.println(d1 - i);
			Calendar cal = toCalendar(y, m, 1);
			cal.add(Calendar.DAY_OF_MONTH, -(d1 - i));
			cals.add(cal);
		}
		// 当月分
		for (int d = 1; d <= calEnd.get(Calendar.DATE); d++) {
			Calendar cal = toCalendar(y, m, d);
			cals.add(cal);
		}
		// 翌月分
		for (int i = 1; i <= 7 - d2; i++) {
//			System.out.println(7 - d2);
			Calendar cal = toCalendar(y, m+1, 1);
			cal.add(Calendar.DAY_OF_MONTH, i - 1);
			cals.add(cal);
		}
		// 全部
//		for (Calendar cal : cals) {
////					System.out.println(new Date(cal.getTimeInMillis()));
////			System.out.println(toDateString(cal));
//		}
		// rowMaxの計算
		int rowMax = 0;
		for (int i = 0; i < cals.size(); i++) {
			int row = i / 7 + 1;
			int col = i % 7 + 1;
//			System.out.println(toDateString(cals.get(i)) + ":" + row + ":" + col);
			if (rowMax < row) {
				rowMax = row;
			}
		}
		System.out.println(rowMax);
		// mat作成
		int i = 0;
//				List<List<String>> mat = new ArrayList<>();
		List<List<Cell>> mat = new ArrayList<>();
		for (int row = 1; row <= rowMax; row++) {
//					List<String> list = new ArrayList<>();
			List<Cell> list = new ArrayList<>();
			for (int col = 1; col <= 7; col++) {
//				System.out.println("row=" + row + ", col=" + col);
//				System.out.println(new Date(cals.get(i).getTimeInMillis()));
//						list.add(Integer.valueOf(cals.get(i).get(Calendar.DATE)).toString());
//						list.add(toCalendarString(cals.get(i)));
				Calendar cal = cals.get(i);
				Cell cell = new Cell();
				cell.setDateString(toDateString(cal));
				cell.setCalendarString(toCalendarString(cal));
//				System.out.println(cell);
				
				// ここからplanの取得
				List<Plan> plans = planRepository.findByDateString(toDateString(cal));
				if (plans.size() > 0) {
					Plan plan = plans.get(0);
//							System.out.println(plan);
//							System.out.println(plan.getBookIdsString());
					cell.setHasPlan(1);
					cell.setPlanId(plan.getId());
					
					if (plan.getBookIdsString() != null && !"[]".equals(plan.getBookIdsString())) {
						List<String> temp = Arrays.asList(
								plan.getBookIdsString().replace("[","").replace("]", "").split(", "));
//						System.out.println(temp);
						List<Book> books = new ArrayList<>();
						for (String idString : temp) {
//									System.out.println(idString);
							Integer bookid = Integer.parseInt(idString);
							Optional<Book> bookOpt = bookRepository.findById(bookid);
							Book book = bookOpt.get();
							books.add(book);
						}
						plan.setBooks(books);
					} else {
						plan.setBooks(null);
					}
//							System.out.println(plan);
					cell.setBooks(plan.getBooks());
					cell.setCount(plan.getBooks().size());
					System.out.println(cell);
				}
				
				list.add(cell);
				
//						if (i == cals.size() - 1) {
//							break;
//						}
				i++;
			}
			mat.add(list);
		}
		System.out.println(mat.size());
//		System.out.println(mat);
		mv.addObject("mat", mat);
		
//				System.out.println("test");
//				for (int i = 0; i < 20; i++) {
//					System.out.println(to2keta(i));
//				}
		
		
		calStart.add(Calendar.DAY_OF_MONTH, -1);
		Integer yPrev = calStart.get(Calendar.YEAR);
		Integer mPrev = calStart.get(Calendar.MONTH)+1;
		calEnd.add(Calendar.DAY_OF_MONTH, 1);
		Integer yNext = calEnd.get(Calendar.YEAR);
		Integer mNext = calEnd.get(Calendar.MONTH)+1;
		mv.addObject("m", m);
		mv.addObject("mNext", mNext);
		mv.addObject("mPrev", mPrev);
		
		String yyyyPrev = to4keta(yPrev);
		String mmPrev = to2keta(mPrev);
		String yyyyNext = to4keta(yNext);
		String mmNext = to2keta(mNext);
		
		mv.addObject("yyyyPrev", yyyyPrev);
		mv.addObject("mmPrev", mmPrev);
		mv.addObject("yyyyNext", yyyyNext);
		mv.addObject("mmNext", mmNext);
		
		mv.setViewName("pattern42/indexPlanCalendar");
		return mv;
	}
	
	
//	2025/12/17pm
	@GetMapping("/insertPlan")
	public ModelAndView insertPlan(ModelAndView mv) {
		System.out.println("insertPlan");
		
		Plan plan = new Plan();
//		plan.setDateString("2025-12-17");
		System.out.println(plan);
		mv.addObject("plan", plan);
		
		// 2025/12/19追加
		List<Book> bookList = bookRepository.findAll();
		System.out.println(bookList);
		mv.addObject("bookList", bookList);
		
		mv.setViewName("pattern42/insertPlan");
		return mv;
	}
	
//	2025/12/24am
	@GetMapping("/insertPlan/{dateString}")
	public ModelAndView insertPlanDateString(
			@PathVariable String dateString,
			ModelAndView mv) {
		System.out.println("insertPlanDateString");
		System.out.println(dateString);
		
		Plan plan = new Plan();
		plan.setDateString(dateString);
		System.out.println(plan);
		mv.addObject("plan", plan);
		
		List<Book> bookList = bookRepository.findAll();
		System.out.println(bookList);
		mv.addObject("bookList", bookList);
		
		mv.setViewName("pattern42/insertPlan");
		return mv;
	}
	
//	2025/12/17pm
	@PostMapping("/insertPlanTable")
	@Transactional(readOnly = false)
	public ModelAndView insertPlanTable(
			@ModelAttribute("plan") Plan plan,
//			@Validated @ModelAttribute("plan") Plan plan,
//			BindingResult result,
			ModelAndView mv) {
		System.out.println("insertPlanTable");
		
//		if (result.hasErrors()) {
//			mv.setViewName("write");
//			return mv;
//		}
		System.out.println(plan);
		plan.setBookIdsString(plan.getBookIds().toString());
		System.out.println(plan);
		planRepository.saveAndFlush(plan);
//		return new ModelAndView("redirect:/");
		
		String yyyy = plan.getDateString().substring(0, 4);
		String mm = plan.getDateString().substring(5, 7);
		System.out.println(yyyy + mm);
		String str = "redirect:/indexPlanCalendar/" + yyyy + "/" + mm;
		System.out.println(str);
		return new ModelAndView(str);
//		mv.setViewName("index");
//		return mv;
	}
	
//	2025/12/18am
	@GetMapping("/updatePlan/{id}")
	public ModelAndView updatePlan(
			@PathVariable Integer id,
			ModelAndView mv) {
		System.out.println("updatePlan");
		System.out.println("id=" + id);
		
		Optional<Plan> data = planRepository.findById(id);
		if (!data.isPresent()) {
			System.out.println(data);				// Optional.empty
			System.out.println(data.isPresent());	// false
			return new ModelAndView("redirect:/");
		}
		System.out.println(data);
		System.out.println(data.isPresent());		// true
		
		Plan plan = data.get();
		// 2025/12/22
		System.out.println(plan);
		System.out.println(plan.getBookIdsString());
		if (plan.getBookIdsString() != null && !"[]".equals(plan.getBookIdsString())) {
			List<String> temp = Arrays.asList(
					plan.getBookIdsString().replace("[","").replace("]", "").split(", "));
			System.out.println(temp);
			List<Book> books = new ArrayList<>();
			List<Integer> bookIds = new ArrayList<>();
			for (String idString : temp) {
				System.out.println(idString);
				Integer bookid = Integer.parseInt(idString);
				Optional<Book> bookOpt = bookRepository.findById(bookid);
				Book book = bookOpt.get();
				books.add(book);
				bookIds.add(book.getId());
			}
			plan.setBooks(books);
			plan.setBookIds(bookIds);
		} else {
			plan.setBooks(null);
			plan.setBookIds(null);
		}
		System.out.println(plan);
		mv.addObject("plan", plan);
		
		// 2025/12/19追加
		List<Book> bookList = bookRepository.findAll();
		System.out.println(bookList);
		mv.addObject("bookList", bookList);
		
		mv.setViewName("pattern42/updatePlan");
		return mv;
	}
	
//	2025/12/18pm
	@PostMapping("/updatePlanTable")
	@Transactional(readOnly = false)
	public ModelAndView updatePlanTable(
			@ModelAttribute("plan") Plan plan,
//			@Validated @ModelAttribute("plan") Plan plan,
//			BindingResult result,
			ModelAndView mv) {
		System.out.println("updatePlanTable");
		
//		if (result.hasErrors()) {
//			mv.setViewName("write");
//			return mv;
//		}
		System.out.println(plan);
		plan.setBookIdsString(plan.getBookIds().toString());
		System.out.println(plan);
		planRepository.saveAndFlush(plan);
//		return new ModelAndView("redirect:/");
		
		String dateString = plan.getDateString();
		String yyyy = dateString.substring(0, 4);
		String mm = dateString.substring(5, 7);
		System.out.println(yyyy + mm);
		String str = "redirect:/indexPlanCalendar/" + yyyy + "/" + mm;
		System.out.println(str);
		return new ModelAndView(str);
	}
	
//	2025/12/18pm
	@GetMapping("/deletePlan/{id}")
	public ModelAndView deletePlan(
			@PathVariable Integer id,
			ModelAndView mv) {
		System.out.println("deletePlan");
		System.out.println("id=" + id);
		
		Optional<Plan> data = planRepository.findById(id);
		if (!data.isPresent()) {
			System.out.println(data);				// Optional.empty
			System.out.println(data.isPresent());	// false
			return new ModelAndView("redirect:/");
		}
		System.out.println(data);
		System.out.println(data.isPresent());		// true
		
		Plan plan = data.get();
		// 2025/12/22
		System.out.println(plan);
		System.out.println(plan.getBookIdsString());
		if (plan.getBookIdsString() != null && !"[]".equals(plan.getBookIdsString())) {
			List<String> temp = Arrays.asList(
					plan.getBookIdsString().replace("[","").replace("]", "").split(", "));
			System.out.println(temp);
			List<Book> books = new ArrayList<>();
			for (String idString : temp) {
				System.out.println(idString);
				Integer bookid = Integer.parseInt(idString);
				Optional<Book> bookOpt = bookRepository.findById(bookid);
				Book book = bookOpt.get();
				books.add(book);
			}
			plan.setBooks(books);
		} else {
			plan.setBooks(null);
		}
		System.out.println(plan);
		mv.addObject("plan", plan);
		mv.setViewName("pattern42/deletePlan");
		return mv;
	}
	
//	2025/12/18pm
	@PostMapping("/deletePlanTable")
	@Transactional(readOnly = false)
	public ModelAndView deletePlanTable(
			@ModelAttribute("plan") Plan plan) {	// idではなくplanを受け取り
		System.out.println("deletePlanTable");
		System.out.println(plan);
		// idとdateStringのみしか保持していないplanを受け取り
		System.out.println(plan.getId());
		System.out.println(plan.getDateString());
		
		// 削除する前に日付を取得しておく必要あり
		String dateString = plan.getDateString();
		String yyyy = dateString.substring(0, 4);
		String mm = dateString.substring(5, 7);
		System.out.println(yyyy + mm);
		
		Integer id = plan.getId();
		planRepository.deleteById(id);
		
		String str = "redirect:/indexPlanCalendar/" + yyyy + "/" + mm;
		System.out.println(str);
		return new ModelAndView(str);
//		return new ModelAndView("redirect:/");
//		return new ModelAndView("redirect:/indexPlanCalendar");
	}
	
	
	
	
	
// ---------- ---------- ---------- ---------- ---------- ----------
// book
	
//	2025/12/18am
	@GetMapping("/insertBook")
	public ModelAndView insertBook(ModelAndView mv) {
		System.out.println("insertBook");
		
		Book book = new Book();
		System.out.println(book);
		mv.addObject("book", book);
		mv.setViewName("pattern42/insertBook");
		return mv;
	}
	
//	2025/12/18pm
	@PostMapping("/insertBookTable")
	@Transactional(readOnly = false)
	public ModelAndView insertBookTable(
			@ModelAttribute("book") Book book,
//			@Validated @ModelAttribute("plan") Plan plan,
//			BindingResult result,
			ModelAndView mv) {
		System.out.println("insertBookTable");
		
//		if (result.hasErrors()) {
//			mv.setViewName("write");
//			return mv;
//		}
		System.out.println(book);
		bookRepository.saveAndFlush(book);
		return new ModelAndView("redirect:/indexBook");
//		mv.setViewName("index");
//		return mv;
	}
	
//	2025/12/18am
	@GetMapping("/indexBook")
	public ModelAndView indexBook(ModelAndView mv) {
		System.out.println("indexBook");
		
		List<Book> books = bookRepository.findAll();
		System.out.println(books);
		mv.addObject("books", books);
		mv.setViewName("pattern42/indexBook");
		return mv;
	}
	
//	2025/12/18pm
	@GetMapping("/updateBook/{id}")
	public ModelAndView update(
			@PathVariable Integer id,
			ModelAndView mv) {
		System.out.println("updateBook");
		System.out.println("id=" + id);
		
		Optional<Book> data = bookRepository.findById(id);
		if (!data.isPresent()) {
			System.out.println(data);				// Optional.empty
			System.out.println(data.isPresent());	// false
			return new ModelAndView("redirect:/");
		}
		System.out.println(data);
		System.out.println(data.isPresent());		// true
		
		Book book = data.get();
		mv.addObject("book", book);
		mv.setViewName("pattern42/updateBook");
		return mv;
	}
	
//	2025/12/18pm
	@PostMapping("/updateBookTable")
	@Transactional(readOnly = false)
	public ModelAndView updateBookTable(
			@ModelAttribute("book") Book book,
//			@Validated @ModelAttribute("plan") Plan plan,
//			BindingResult result,
			ModelAndView mv) {
		System.out.println("updateBookTable");
		
//		if (result.hasErrors()) {
//			mv.setViewName("write");
//			return mv;
//		}
		System.out.println(book);
		bookRepository.saveAndFlush(book);
		return new ModelAndView("redirect:/indexBook");
	}
	
//	2025/12/18pm
	@GetMapping("/deleteBook/{id}")
	public ModelAndView deleteBook(
			@PathVariable Integer id,
			ModelAndView mv) {
		System.out.println("deleteBook");
		System.out.println("id=" + id);
		
		Optional<Book> data = bookRepository.findById(id);
		if (!data.isPresent()) {
			System.out.println(data);				// Optional.empty
			System.out.println(data.isPresent());	// false
			return new ModelAndView("redirect:/");
		}
		System.out.println(data);
		System.out.println(data.isPresent());		// true
		
		Book book = data.get();
		mv.addObject("book", book);
		mv.setViewName("pattern42/deleteBook");
		return mv;
	}
	
//	2025/12/18pm
	@PostMapping("/deleteBookTable")
	@Transactional(readOnly = false)
	public ModelAndView deleteBookTable(
			@ModelAttribute("book") Book book) {
		System.out.println("deleteBookTable");
		System.out.println(book);
		System.out.println(book.getId());
		Integer id = book.getId();
		bookRepository.deleteById(id);
		return new ModelAndView("redirect:/indexBook");
	}
	
	
	
// ---------- ---------- ---------- ---------- ---------- ----------
//	2025/12/19am
	public List<Integer> toIdList(String idsString) {
//		String tmp = "[1, 2, 3, 4, 5, 6, 7]";
		List<String> idsStringList = Arrays.asList(
//				tmp.replace("[", "").replace("]", "").split(", "));
				idsString.replace("[", "").replace("]", "").split(", "));
		List<Integer> list = new ArrayList<>();
		for (String str : idsStringList) {
			System.out.println(str);
			System.out.println(Integer.parseInt(str));
			list.add(Integer.parseInt(str));
		}
		return list;
	}
	
// ---------- ---------- ---------- ---------- ---------- ----------
//	2025/12/23
	@GetMapping("/test2")
	public ModelAndView test2(ModelAndView mv) {
		System.out.println("test2");
		// 2025/12/23 カレンダー計算
//		String dateString = "2025-11-01";
//		Integer y = Integer.parseInt(dateString.substring(0, 4));
//		System.out.println(y);
//		Integer m = Integer.parseInt(dateString.substring(5, 7));
//		System.out.println(m);
//		Integer d = Integer.parseInt(dateString.substring(8, 10));
//		System.out.println(d);
//		Calendar cal = Calendar.getInstance();
//		cal.set(y, m-1, d);
//		System.out.println(new Date(cal.getTimeInMillis()));
//		System.out.println(cal.get(Calendar.YEAR));
//		System.out.println(cal.get(Calendar.MONTH)+1);
//		System.out.println(cal.get(Calendar.DATE));
//		System.out.println(cal.get(Calendar.DAY_OF_WEEK));
//		System.out.println(cal.get(Calendar.DAY_OF_WEEK_IN_MONTH));
		
//		System.out.println("---");
//		System.out.println(new Date(toCalendar("2025-12-24").getTimeInMillis()));
//		System.out.println("---");
		
		// 年・月を指定して、カレンダー計算
		String yyyy = "2025";
		String mm = "12";
		Integer y = Integer.parseInt(yyyy);
		Integer m = Integer.parseInt(mm);
		System.out.println(y);
		System.out.println(m);
		Calendar calStart = toCalendar(y, m, 1);
		Calendar calEnd = toCalendar(y, m+1, 1);
		calEnd.add(Calendar.DAY_OF_MONTH, -1);
		System.out.println(new Date(calStart.getTimeInMillis()));
		System.out.println(new Date(calEnd.getTimeInMillis()));
		
		Integer d1 = calStart.get(Calendar.DAY_OF_WEEK);
		Integer d2 = calEnd.get(Calendar.DAY_OF_WEEK);
		System.out.println(d1);
		List<Calendar> cals = new ArrayList<>();
		// 前月分
		for (int i = 1; i < d1; i++) {
			System.out.println(d1 - i);
			Calendar cal = toCalendar(y, m, 1);
			cal.add(Calendar.DAY_OF_MONTH, -(d1 - i));
			cals.add(cal);
		}
		// 当月分
		for (int d = 1; d <= calEnd.get(Calendar.DATE); d++) {
			Calendar cal = toCalendar(y, m, d);
			cals.add(cal);
		}
		// 翌月分
		for (int i = 1; i <= 7 - d2; i++) {
			System.out.println(7 - d2);
			Calendar cal = toCalendar(y, m+1, 1);
			cal.add(Calendar.DAY_OF_MONTH, i - 1);
			cals.add(cal);
		}
		// 全部
		for (Calendar cal : cals) {
//			System.out.println(new Date(cal.getTimeInMillis()));
			System.out.println(toDateString(cal));
		}
		int rowMax = 0;
		for (int i = 0; i < cals.size(); i++) {
			int row = i / 7 + 1;
			int col = i % 7 + 1;
			System.out.println(toDateString(cals.get(i)) + ":" + row + ":" + col);
			if (rowMax < row) {
				rowMax = row;
			}
		}
		System.out.println(rowMax);
		int i = 0;
//		List<List<String>> mat = new ArrayList<>();
		List<List<Cell>> mat = new ArrayList<>();
		for (int row = 1; row <= rowMax; row++) {
//			List<String> list = new ArrayList<>();
			List<Cell> list = new ArrayList<>();
			for (int col = 1; col <= 7; col++) {
				System.out.println("row=" + row + ", col=" + col);
				System.out.println(new Date(cals.get(i).getTimeInMillis()));
//				list.add(Integer.valueOf(cals.get(i).get(Calendar.DATE)).toString());
//				list.add(toCalendarString(cals.get(i)));
				Calendar cal = cals.get(i);
				Cell cell = new Cell();
				cell.setDateString(toDateString(cal));
				cell.setCalendarString(toCalendarString(cal));
				System.out.println(cell);
				
				// ここからplanの取得
				List<Plan> plans = planRepository.findByDateString(toDateString(cal));
				if (plans.size() > 0) {
					Plan plan = plans.get(0);
//					System.out.println(plan);
//					System.out.println(plan.getBookIdsString());
					cell.setHasPlan(1);
					cell.setPlanId(plan.getId());
					
					if (plan.getBookIdsString() != null && !"[]".equals(plan.getBookIdsString())) {
						List<String> temp = Arrays.asList(
								plan.getBookIdsString().replace("[","").replace("]", "").split(", "));
						System.out.println(temp);
						List<Book> books = new ArrayList<>();
						for (String idString : temp) {
//							System.out.println(idString);
							Integer bookid = Integer.parseInt(idString);
							Optional<Book> bookOpt = bookRepository.findById(bookid);
							Book book = bookOpt.get();
							books.add(book);
						}
						plan.setBooks(books);
					} else {
						plan.setBooks(null);
					}
//					System.out.println(plan);
					cell.setBooks(plan.getBooks());
					cell.setCount(plan.getBooks().size());
					System.out.println(cell);
				}
				
				list.add(cell);
				
//				if (i == cals.size() - 1) {
//					break;
//				}
				i++;
			}
			mat.add(list);
		}
		System.out.println(mat.size());
		System.out.println(mat);
		mv.addObject("mat", mat);
		
//		System.out.println("test");
//		for (int i = 0; i < 20; i++) {
//			System.out.println(to2keta(i));
//		}
		
		
		calStart.add(Calendar.DAY_OF_MONTH, -1);
		Integer mPrev = calStart.get(Calendar.MONTH)+1;
		calEnd.add(Calendar.DAY_OF_MONTH, 1);
		Integer mNext = calEnd.get(Calendar.MONTH)+1;
		mv.addObject("m", m);
		mv.addObject("mNext", mNext);
		mv.addObject("mPrev", mPrev);
		
		mv.setViewName("pattern42/test");
		return mv;
//		return new ModelAndView("redirect:/test");
		
	}
	
//	2025/12/23
	public Calendar toCalendar(Integer y, Integer m, Integer d) {
		Calendar cal = Calendar.getInstance();
		cal.set(y, m-1, d);
		return cal;
	}
//	2025/12/23 オーバーロード
	public Calendar toCalendar(String dateString) {
		Integer y = Integer.parseInt(dateString.substring(0, 4));
		Integer m = Integer.parseInt(dateString.substring(5, 7));
		Integer d = Integer.parseInt(dateString.substring(8, 10));
//		Calendar cal = Calendar.getInstance();
//		cal.set(y, m-1, d);
//		return cal;
		return toCalendar(y, m, d);
	}
	
//	2025/12/23
	public String toDateString(Calendar cal) {
		Integer y = cal.get(Calendar.YEAR);
		Integer m = cal.get(Calendar.MONTH)+1;
		Integer d = cal.get(Calendar.DATE);
//		String dateString = Long.valueOf(y * 10000L + m * 100 + d).toString();
		String dateString = Integer.valueOf(y).toString() + "-" + to2keta(m) + "-" + to2keta(d);
		return dateString;
	}
//	2025/12/23
	public String to2keta(Integer n) {
		String str = "00" + n.toString();
		int len = str.length();
		return str.substring(len - 2, len);
	}
//	2025/12/24
	public String to4keta(Integer n) {
		String str = "0000" + n.toString();
		int len = str.length();
		return str.substring(len - 4, len);
	}
//	2025/12/23
	public String toCalendarString(Calendar cal) {
//		Integer y = cal.get(Calendar.YEAR);
		Integer m = cal.get(Calendar.MONTH)+1;
		Integer d = cal.get(Calendar.DATE);
		String dateString = Integer.valueOf(m).toString() + "/" + Integer.valueOf(d);
		return dateString;
	}
	
//	2025/12/18am
	@GetMapping("/test")
	public ModelAndView test(ModelAndView mv) {
		System.out.println("test");
		
		// 2025/2025/12/17 th:eachの２重ループの確認
		List<List<Integer>> mat = List.of(
				List.of(1,2,3,4,5,6,7),
				List.of(1,2,3,4,5,6,7),
				List.of(1,2,3,4,5,6,7),
				List.of(1,2,3,4,5,6,7),
				List.of(1,2,3,4,5,6,7));
		for (List<Integer> row : mat) {
			for (Integer cell : row) {
				System.out.print(cell + " ");
			}
			System.out.println();
		}
		mv.addObject("mat", mat);
//		
//		// 2025/12/19 toIdList()メソッドの確認
//		String str = "[1, 2, 3, 4, 5, 6]";
//		System.out.println(str);
//		List<Integer> list = toIdList(str);
//		System.out.println(list);
//		
//		// 2025/12/23 Planデータをセルに渡す
//		List<Plan> plans = planRepository.findAll();
//		for (Plan plan : plans) {
//			System.out.println(plan);
//			System.out.println(plan.getBookIdsString());
//			if (plan.getBookIdsString() != null && !"[]".equals(plan.getBookIdsString())) {
//				List<String> temp = Arrays.asList(
//						plan.getBookIdsString().replace("[","").replace("]", "").split(", "));
//				System.out.println(temp);
//				List<Book> books = new ArrayList<>();
//				for (String idString : temp) {
//					System.out.println(idString);
//					Integer bookid = Integer.parseInt(idString);
//					Optional<Book> bookOpt = bookRepository.findById(bookid);
//					Book book = bookOpt.get();
//					books.add(book);
//				}
//				plan.setBooks(books);
//			} else {
//				plan.setBooks(null);
//			}
//		}
////		for (int i = 0; i < plans.size(); i++) {
//		List<List<Plan>> planMat = List.of(
//				List.of(plans.get(0),
//						plans.get(1),
//						plans.get(2),
//						plans.get(3),
//						plans.get(4),
//						plans.get(5),
//						plans.get(6)),
//				List.of(plans.get(7),
//						plans.get(8),
//						plans.get(9),
//						plans.get(10),
//						plans.get(11),
//						plans.get(12),
//						plans.get(13))
//				);
//		System.out.println(plans);
//		mv.addObject("planMat", planMat);
//		
//		
//		
		mv.setViewName("pattern42/test");
		return mv;
	}
	
}
