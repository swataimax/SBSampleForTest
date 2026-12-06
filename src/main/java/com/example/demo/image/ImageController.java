package com.example.demo.image;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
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
import org.springframework.web.multipart.MultipartFile;

@Controller
public class ImageController {
	// ----- パターン２ ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	// 2026/11/20
	
	@Autowired
	FoodRepository foodRepository;
	
	@GetMapping("/image/list")
	public String imageList(Model model) {
		System.out.println("/image/list");
		List<FoodEntity> list = foodRepository.findAll();
		model.addAttribute("list", list);
		return "image/list";
	}
	
	
	// ファイル名をそのまま登録
	@GetMapping("/image/write1")
	public String imageWrite1(Model model) {
		System.out.println("/image/write1");
		FoodEntity food = new FoodEntity();
		model.addAttribute("food", food);
		System.out.println(food);
		return "image/write1";
	}
	
	@GetMapping("/image/update1/{id}")
	public String imageUpdate1(
			@PathVariable Integer id, Model model) {
		System.out.println("/image/update1/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "image/update1";
	}
	
	@PostMapping("/image/insert1")
	@Transactional(readOnly = false)
	public String imageInsert1(
			@RequestParam() MultipartFile file,
			@ModelAttribute @Validated FoodEntity food,
			BindingResult result, 
			Model model) {
		System.out.println("/image/insert1");
		System.out.println(food);
		
		if (result.hasErrors()) {
			if (food.getId() == null) { // IDが未設定の場合
				return "image/write1";
			} else { // IDが設定されている場合
				return "image/update1";
			}
		}
		
		if (!file.isEmpty()) {
			String filename = file.getOriginalFilename();
			
			// 画像コピー
			String dstPath = "C:\\pleiades\\workspace\\SBSampleForTest\\src\\main\\resources\\static\\img\\" + filename;
//			String dstPath = "src\\main\\resources\\static\\img\\" + filename;
			System.out.println(dstPath);
			try (BufferedInputStream bis = new BufferedInputStream(file.getInputStream());
					BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(dstPath));) {
				for (int b; (b = bis.read()) != -1;) {
					bos.write(b);
				}
			} catch (IOException e) {
				e.getStackTrace();
			}
			
//			// 画像コピー nioのPath,Paths,Filesを使って画像コピー
//			try {
//				// Path path = Paths.get("/src/main/resources/static/img/" + file.getOriginalFilename());
//				// Path path = Paths.get("src/main/resources/static/img/" + file.getOriginalFilename());
//				Path path = Paths.get("src/main/resources/static/img/" + filename);
//				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
//			} catch (IOException e) {
//				e.getStackTrace();
//			}
			
			food.setFilename(filename);
		}
		
		System.out.println(food); 	// filename=・・・
		foodRepository.saveAndFlush(food);
		
		return "redirect:/image/list";
	}
	// 画像コピー
	// https://spring.pleiades.io/spring-framework/docs/current/javadoc-api/org/springframework/web/multipart/MultipartFile.html
	// String dstPath = "C:\\pleiades\\workspace\\SBSampleForTest\\src\\main\\resources\\static\\img\\" + file.getOriginalFilename();
	// 2026/05/25 相対パスでOK
	// 2026/05/25 nioのPath,Paths,Filesを使って画像コピー
	// https://docs.oracle.com/javase/jp/25/docs/api/java.base/java/nio/file/Files.html
	
	
	// ファイル名の先頭にIDを追加
	@GetMapping("/image/write2")
	public String imageWrite2(Model model) {
		System.out.println("/image/write2");
		FoodEntity food = new FoodEntity();
		model.addAttribute("food", food);
		System.out.println(food);
		return "image/write2";
	}
	
	@GetMapping("/image/update2/{id}")
	public String imageUpdate2(
			@PathVariable Integer id, Model model) {
		System.out.println("/image/update2/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "image/update2";
	}
	
	// ID付きファイル名を登録
	@PostMapping("/image/insert2")
	@Transactional(readOnly = false)
	public String imageInsert2(
			@RequestParam(required = false) MultipartFile file,
//			@RequestParam() MultipartFile file,
			@ModelAttribute @Validated FoodEntity food,
			BindingResult result, 
			Model model) {
		System.out.println("/image/insert2");
		System.out.println(food);
		
		if (result.hasErrors()) {
			if (food.getId() == null) { // IDが未設定の場合
				return "image/write2";
			} else { // IDが設定されている場合
				return "image/update2";
			}
		}
		
		String filename0 = null;	// 登録済みのファイル名
		if (food.getId() == null) { // IDが未設定＝登録の場合
			// DBに登録してIDをセット
			foodRepository.saveAndFlush(food);
		} else {					// IDが設定済み＝更新の場合
			// filenameを取得
			Optional<FoodEntity> data = foodRepository.findById(food.getId());
			filename0 = data.get().getFilename();
			food.setFilename(filename0);
		}
		System.out.println(food);
		
		if (!file.isEmpty()) {
			// 既に登録されているファイルがあれば削除
			if (filename0 != null) {
				Path deletePath = Paths.get("src/main/resources/static/img/" + filename0);
				try {
					Files.deleteIfExists(deletePath);
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			
			String filename = file.getOriginalFilename();
			filename = food.getId() + "_" + filename;		// ファイル名の先頭にIDを追加
			
			// 画像コピー
			try {
				Path path = Paths.get("src/main/resources/static/img/" + filename);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException e) {
				e.getStackTrace();
			}
			
			food.setFilename(filename);
		}
		
		System.out.println(food); 	// filename=・・・
		foodRepository.saveAndFlush(food);
		
		return "redirect:/image/list";
	}
	
	
	// ID名のディレクトリを追加
	@GetMapping("/image/write3")
	public String imageWrite3(Model model) {
		System.out.println("/image/write3");
		FoodEntity food = new FoodEntity();
		model.addAttribute("food", food);
		System.out.println(food);
		return "image/write3";
	}
	
	@GetMapping("/image/update3/{id}")
	public String imageUpdate3(
			@PathVariable Integer id, Model model) {
		System.out.println("/image/update3/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "image/update3";
	}
	
	// ID付きファイル名を登録
	@PostMapping("/image/insert3")
	@Transactional(readOnly = false)
	public String imageInsert3(
			@RequestParam(required = false) MultipartFile file,
//				@RequestParam() MultipartFile file,
			@ModelAttribute @Validated FoodEntity food,
			BindingResult result, 
			Model model) {
		System.out.println("/image/insert3");
		System.out.println(food);
		
		if (result.hasErrors()) {
			if (food.getId() == null) { // IDが未設定の場合
				return "image/write3";
			} else { // IDが設定されている場合
				return "image/update3";
			}
		}
		
		String filename0 = null;	// 登録済みのファイル名
		if (food.getId() == null) { // IDが未設定＝登録の場合
			// DBに登録してIDをセット
			foodRepository.saveAndFlush(food);
		} else {					// IDが設定済み＝更新の場合
			// filenameを取得
			Optional<FoodEntity> data = foodRepository.findById(food.getId());
			filename0 = data.get().getFilename();
			food.setFilename(filename0);
		}
		System.out.println(food);
		
		if (!file.isEmpty()) {
			// ID名のディレクトリを作成
			Integer id = food.getId();
			String filename = file.getOriginalFilename();
			Path dirPath = Paths.get("src/main/resources/static/img/" + id);
			if (!Files.exists(dirPath)) {
				try {
					Files.createDirectory(dirPath);
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			
			// 既に登録されているファイルがあれば削除
			if (filename0 != null) {
				Path deletePath = Paths.get("src/main/resources/static/img/" + filename0);
				try {
					Files.deleteIfExists(deletePath);
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			
			// 画像コピー
			try {
				Path path = Paths.get("src/main/resources/static/img/" + id + "/" + filename);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException e) {
				e.getStackTrace();
			}
			
			food.setFilename(id + "/" + filename);
		}
		
		System.out.println(food); 	// filename=・・・
		foodRepository.saveAndFlush(food);
		
		return "redirect:/image/list";
	}
	
	
	@GetMapping("/image/detail/{id}")
	public String imageDetail(@PathVariable Integer id, Model model) {
		System.out.println("/image/detail/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get()); // Optionalから取得
		return "image/detail";
	}
	
	@GetMapping("/image/delete1/{id}")
	public String imageDelete1(@PathVariable Integer id, Model model) {
		System.out.println("/image/delete1/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "image/delete1";  
	}
	
	@PostMapping("/image/remove1")
	@Transactional(readOnly = false)
	public String imageRemove1(
			@ModelAttribute("food") FoodEntity food) {
		System.out.println("/image/remove1");
		int id = food.getId();
		System.out.println("id=" + id);
		foodRepository.deleteById(id);
		
		// ファイル削除
		System.out.println(food.getFilename());
		try {
			Path path = Paths.get("src/main/resources/static/img/" + food.getFilename());
//			Files.delete(path);
			Files.deleteIfExists(path);
		} catch (IOException e) {
			e.getStackTrace();
		}
		
		return "redirect:/image/list";
	}
	
	@GetMapping("/image/delete2/{id}")
	public String imageDelete2(@PathVariable Integer id, Model model) {
		System.out.println("/image/delete2/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "image/delete2";  
	}
	
	@PostMapping("/image/remove2")
	@Transactional(readOnly = false)
	public String imageRemove2(
			@ModelAttribute("food") FoodEntity food) {
		System.out.println("/image/remove2");
		int id = food.getId();
		System.out.println("id=" + id);
		foodRepository.deleteById(id);
		
		// ファイル削除
		System.out.println(food.getFilename());
		try {
			Path path = Paths.get("src/main/resources/static/img/" + food.getFilename());
//			Files.delete(path);
			Files.deleteIfExists(path);
		} catch (IOException e) {
			e.getStackTrace();
		}
		
		return "redirect:/image/list";
	}
	
	@GetMapping("/image/delete3/{id}")
	public String imageDelete3(@PathVariable Integer id, Model model) {
		System.out.println("/image/delete3/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "image/delete3";
	}
	
	@PostMapping("/image/remove3")
	@Transactional(readOnly = false)
	public String imageRemove3(
			@ModelAttribute("food") FoodEntity food) {
		System.out.println("/image/remove3");
		int id = food.getId();
		System.out.println("id=" + id);
		foodRepository.deleteById(id);
		
		// ファイル削除
		System.out.println(food.getFilename());
		try {
			Path path = Paths.get("src/main/resources/static/img/" + food.getFilename());
//			Files.delete(path);
			Files.deleteIfExists(path);
		} catch (IOException e) {
			e.getStackTrace();
		}
		// ディレクトリ削除
		Path dirPath = Paths.get("src/main/resources/static/img/" + id);
		System.out.println(dirPath);
		System.out.println(Files.exists(dirPath));
		if (Files.exists(dirPath)) {
			try {
				boolean deleted = Files.deleteIfExists(dirPath);
				System.out.println(deleted);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		
		return "redirect:/image/list";
	}
	

}
