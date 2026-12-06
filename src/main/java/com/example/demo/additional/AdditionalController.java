package com.example.demo.additional;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.DiaryEntity;
import com.example.demo.DiaryRepository;

@Controller
public class AdditionalController {
	@Autowired
	DiaryRepository repository;
	
	// ----- paging ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	
	// 2026/06/16 ページング
	@GetMapping("/paging1")
	public String paging1(
			@PageableDefault(size = 5) Pageable pageable,
			Model model) {
		System.out.println("/paging1");
		Page<DiaryEntity> list = repository.findAll(pageable);
		model.addAttribute("list", list);
		return "additional/paging1";
	}
	
	// 2026/10/25 ページングの別の方法
	@GetMapping("/paging2")
	public String paging2(
			@PageableDefault(size = 5) Pageable pageable,
			Model model) {
		System.out.println("/paging2");
		System.out.println("getPageNumber=" + pageable.getPageNumber());	// 0スタート
		System.out.println("pageSize=" + pageable.getPageSize());
		System.out.println("Sort=" + pageable.getSort());
		Pageable newPageable = PageRequest.of(
				pageable.getPageNumber(),
				pageable.getPageSize());
		Page<DiaryEntity> list = repository.findAll(newPageable);
		model.addAttribute("list", list);
		return "additional/paging2";
	}
	
	
	// ----- sort ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	
	// 2026/10/24 ソート（並び替え）
	@GetMapping("/sort")
	public String sort(
			Model model) {
		System.out.println("/sort");
		List<DiaryEntity> list = repository.findAll();
		model.addAttribute("list", list);
		model.addAttribute("jun", "");
		model.addAttribute("sortForm", new SortForm());		// sort2のため
		return "additional/sort";
	}
	
	@PostMapping("/sort1")
	public String sort1(
			@RequestParam("jun") String jun,
			Model model) {
		System.out.println("/sort1");
		System.out.println("jun=" + jun);
		List<DiaryEntity> list;
		if ("昇順".equals(jun)) {
			list = repository.findAllByOrderByTitleAsc();
		} else if ("降順".equals(jun)){
			list = repository.findAllByOrderByTitleDesc();	
		} else {
			list = repository.findAll();
		}
		model.addAttribute("list", list);
		model.addAttribute("jun", jun);
		model.addAttribute("sortForm", new SortForm());		// sort2のため
		return "additional/sort";
	}
	
	@PostMapping("/sort2")
	public String sort2(
			@ModelAttribute("sortForm") SortForm sortForm,
			Model model) {
		System.out.println("/sort2");
		System.out.println("sortForm=" + sortForm);
		List<DiaryEntity> list;
		if ("昇順".equals(sortForm.getJun2())) {
			list = repository.findAll(Sort.by(Sort.Direction.ASC, "title"));
		} else if ("降順".equals(sortForm.getJun2())) {
			list = repository.findAll(Sort.by(Sort.Direction.DESC, "title"));	
		} else {
			list = repository.findAll(Sort.by(Sort.Direction.ASC, "id"));
		}
		model.addAttribute("list", list);
		model.addAttribute("sortForm", sortForm);
		return "additional/sort";
	}
	
	@PostMapping("/sort3")
	public String sort3(
			@RequestParam("sortColumn") String sortColumn,
			@RequestParam("sortDirection") String sortDirection,
			Model model) {
		System.out.println("/sort3");
		System.out.println("sortColumn=" + sortColumn);
		System.out.println("sortDirection=" + sortDirection);
		if ("--".equals(sortDirection)) {
			sortDirection = "昇順";
		}
		Sort sort = "降順".equals(sortDirection) ?
				Sort.by(Sort.Direction.DESC, sortColumn) : Sort.by(Sort.Direction.ASC, sortColumn);	
		List<DiaryEntity> list = repository.findAll(sort);
		model.addAttribute("list", list);
		model.addAttribute("sortColumn", sortColumn);
		model.addAttribute("sortDirection", sortDirection);
		model.addAttribute("sortForm", new SortForm());		// sort2のため
		return "additional/sort";
	}
	
	
	
	// ----- paging + sort ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	
	// 2026/10/25 ページング・ソート
	@GetMapping("/pagingsort")
	public String pagingsort(
			@PageableDefault(size = 5) Pageable pageable,
			HttpSession session,
			Model model) {
		System.out.println("/pagingsort");
		System.out.println("getPageNumber=" + pageable.getPageNumber());	// 0スタート
		System.out.println("pageSize=" + pageable.getPageSize());
		System.out.println("Sort=" + pageable.getSort());
//			Sort sort = Sort.by(Sort.Direction.ASC, "id").and(Sort.by(Sort.Direction.ASC, "date"));
//			Sort sort = Sort.by(Sort.Direction.ASC, "date");
		Page<DiaryEntity> list = repository.findAll(pageable);
		model.addAttribute("list", list);
		String sortColumn = "id";
		String sortDirection = "昇順";
		model.addAttribute("sortColumn", sortColumn);
		model.addAttribute("sortDirection", sortDirection);
		session.setAttribute("sortColumn", sortColumn);
		session.setAttribute("sortDirection", sortDirection);
		return "additional/pagingsort";
	}
	
	@PostMapping("/pagingsort")
	public String pagingsortPost(
			@RequestParam("sortColumn") String sortColumn,
			@RequestParam("sortDirection") String sortDirection,
			HttpSession session,
			Model model) {
		System.out.println("/pagingsortPost");
		System.out.println("sortColumn=" + sortColumn);
		System.out.println("sortDirection=" + sortDirection);
		if ("--".equals(sortDirection)) {
			sortDirection = "昇順";
		}
		System.out.println("sortColumn=" + sortColumn);
		System.out.println("sortDirection=" + sortDirection);
		session.setAttribute("sortColumn", sortColumn);
		session.setAttribute("sortDirection", sortDirection);
		return "redirect:/pagingsort1";
	}
	
	@GetMapping("/pagingsort1")
	public String pagingsort1(
			@PageableDefault(size = 5) Pageable pageable,
			HttpSession session,
			Model model) {
		System.out.println("/pagingsort1");
		System.out.println("getPageNumber=" + pageable.getPageNumber());	// 0スタート
		System.out.println("pageSize=" + pageable.getPageSize());
		System.out.println("Sort=" + pageable.getSort());
		String sortColumn = (String)session.getAttribute("sortColumn");
		String sortDirection = (String)session.getAttribute("sortDirection");
		System.out.println("sortColumn=" + sortColumn);
		System.out.println("sortDirection=" + sortDirection);
		Sort sort = "降順".equals(sortDirection) ?
				Sort.by(Sort.Direction.DESC, sortColumn) : Sort.by(Sort.Direction.ASC, sortColumn);	
		Pageable newPageable = PageRequest.of(
				pageable.getPageNumber(),
				pageable.getPageSize(),
				sort);
		Page<DiaryEntity> list = repository.findAll(newPageable);
		model.addAttribute("list", list);
		model.addAttribute("sortColumn", sortColumn);
		model.addAttribute("sortDirection", sortDirection);
		return "additional/pagingsort";
	}
	
	
	// ----- 一括削除 ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	
	// 2026/10/25 一括削除
	@GetMapping("/bulkdelete")
	public String bulkdelete(
			Model model) {
		System.out.println("/bulkdelete");
		List<DiaryEntity> list = repository.findAll();
		model.addAttribute("list", list);
		return "additional/bulkdelete";
	}
	
	@PostMapping("/bulkdelete")
	public String bulkdeletePost(
			@RequestParam("deleteIds") List<Integer> deleteIds,
			Model model) {
		System.out.println("/bulkdeletePost");
		System.out.println("deleteIds=" + deleteIds);
		for (Integer id : deleteIds) {
			repository.deleteById(id);
		}
		return "redirect:/bulkdelete";
	}
	
	
}
