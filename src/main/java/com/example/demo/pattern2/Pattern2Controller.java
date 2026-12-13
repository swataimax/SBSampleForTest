package com.example.demo.pattern2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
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
public class Pattern2Controller {
	// ----- パターン２ ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	// 2026/11/20
	
	@Autowired
	FoodRepository foodRepository;
	
	@GetMapping("/pattern2/top")
	public String imageList(Model model) {
		System.out.println("/pattern2/top");
		List<FoodEntity> list = foodRepository.findAll();
		model.addAttribute("list", list);
		return "pattern2/top";
	}
	
	
	// ファイル名をそのまま登録
	@GetMapping("/pattern2/write1")
	public String imageWrite1(Model model) {
		System.out.println("/pattern2/write1");
		FoodEntity food = new FoodEntity();
		model.addAttribute("food", food);
		System.out.println(food);
		return "pattern2/write1";
	}
	
	@GetMapping("/pattern2/update1/{id}")
	public String imageUpdate1(
			@PathVariable Integer id, Model model) {
		System.out.println("/pattern2/update1/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "pattern2/update1";
	}
	
	@PostMapping("/pattern2/insert1")
	@Transactional(readOnly = false)
	public String imageInsert1(
			@RequestParam() MultipartFile file,
			@ModelAttribute @Validated FoodEntity food,
			BindingResult result, 
			Model model) {
		System.out.println("/pattern2/insert1");
		System.out.println(food);
		
		if (result.hasErrors()) {
			if (food.getId() == null) { // IDが未設定の場合
				return "pattern2/write1";
			} else { // IDが設定されている場合
				return "pattern2/update1";
			}
		}
		
		if (!file.isEmpty()) {
//			String filename = file.getOriginalFilename();
//			
//			// 画像コピー
////			String dstPath = "C:\\pleiades\\workspace\\SBSampleForTest\\src\\main\\resources\\static\\img\\" + filename;
//			String dstPath = "src\\main\\resources\\static\\img1\\" + filename;
//			System.out.println(dstPath);
//			try (BufferedInputStream bis = new BufferedInputStream(file.getInputStream());
//					BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(dstPath));) {
//				for (int b; (b = bis.read()) != -1;) {
//					bos.write(b);
//				}
//			} catch (IOException e) {
//				e.getStackTrace();
//			}
			
			// 画像コピー	// nioのPath,Paths,Filesを使って画像コピー
			String filename = file.getOriginalFilename();
			filename = "img1/" + filename;
			try {
				// Path path = Paths.get("/src/main/resources/static/img/" + file.getOriginalFilename());
				// Path path = Paths.get("src/main/resources/static/img/" + file.getOriginalFilename());
				Path path = Paths.get("src/main/resources/static/" + filename);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException e) {
				e.getStackTrace();
			}
			// filenameセット
			food.setFilename(filename);
		}
		
		System.out.println(food); 	// filename=・・・
		foodRepository.saveAndFlush(food);
		
		return "redirect:/pattern2/top";
	}
	// 画像コピー
	// https://spring.pleiades.io/spring-framework/docs/current/javadoc-api/org/springframework/web/multipart/MultipartFile.html
	// String dstPath = "C:\\pleiades\\workspace\\SBSampleForTest\\src\\main\\resources\\static\\img\\" + file.getOriginalFilename();
	// 2026/05/25 相対パスでOK
	// 2026/05/25 nioのPath,Paths,Filesを使って画像コピー
	// https://docs.oracle.com/javase/jp/25/docs/api/java.base/java/nio/file/Files.html
	
	
	// ファイル名の先頭にIDを追加
	@GetMapping("/pattern2/write2")
	public String imageWrite2(Model model) {
		System.out.println("/pattern2/write2");
		FoodEntity food = new FoodEntity();
		model.addAttribute("food", food);
		System.out.println(food);
		return "pattern2/write2";
	}
	
	@GetMapping("/pattern2/update2/{id}")
	public String imageUpdate2(
			@PathVariable Integer id, Model model) {
		System.out.println("/pattern2/update2/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "pattern2/update2";
	}
	
	// ID付きファイル名を登録
	@PostMapping("/pattern2/insert2")
	@Transactional(readOnly = false)
	public String imageInsert2(
			@RequestParam(required = false) MultipartFile file,
//			@RequestParam() MultipartFile file,
			@ModelAttribute @Validated FoodEntity food,
			BindingResult result, 
			Model model) {
		System.out.println("/pattern2/insert2");
		System.out.println(food);
		
		if (result.hasErrors()) {
			if (food.getId() == null) { // IDが未設定の場合
				return "pattern2/write2";
			} else { // IDが設定されている場合
				return "pattern2/update2";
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
				Path deletePath = Paths.get("src/main/resources/static/" + filename0);
				try {
					Files.deleteIfExists(deletePath);
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			
			// 画像コピー
			String filename = file.getOriginalFilename();
			filename = "img2/" + food.getId() + "_" + filename;		// ファイル名の先頭にIDを追加
			try {
				Path path = Paths.get("src/main/resources/static/" + filename);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException e) {
				e.getStackTrace();
			}
			// filenameセット
			food.setFilename(filename);
		}
		
		System.out.println(food); 	// filename=・・・
		foodRepository.saveAndFlush(food);
		
		return "redirect:/pattern2/top";
	}
	
	
	// ID名のディレクトリを追加
	@GetMapping("/pattern2/write3")
	public String imageWrite3(Model model) {
		System.out.println("/pattern2/write3");
		FoodEntity food = new FoodEntity();
		model.addAttribute("food", food);
		System.out.println(food);
		return "pattern2/write3";
	}
	
	@GetMapping("/pattern2/update3/{id}")
	public String imageUpdate3(
			@PathVariable Integer id, Model model) {
		System.out.println("/pattern2/update3/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "pattern2/update3";
	}
	
	// ID付きファイル名を登録
	@PostMapping("/pattern2/insert3")
	@Transactional(readOnly = false)
	public String imageInsert3(
			@RequestParam(required = false) MultipartFile file,
//				@RequestParam() MultipartFile file,
			@ModelAttribute @Validated FoodEntity food,
			BindingResult result, 
			Model model) {
		System.out.println("/pattern2/insert3");
		System.out.println(food);
		
		if (result.hasErrors()) {
			if (food.getId() == null) { // IDが未設定の場合
				return "pattern2/write3";
			} else { // IDが設定されている場合
				return "pattern2/update3";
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
			if (filename0 != null && !("".equals(filename0))) {
				food.setFilename(filename0);
			}
		}
		System.out.println(food);
		
		if (!file.isEmpty()) {
			// ID名のディレクトリを作成
			Integer id = food.getId();
			String filename = file.getOriginalFilename();
			Path dirPath = Paths.get("src/main/resources/static/img3/" + id);
			if (!Files.exists(dirPath)) {
				try {
					Files.createDirectory(dirPath);
				} catch (IOException e) {
					e.printStackTrace();
					System.out.println("e");
				}
			}
			
			// 既に登録されているファイルがあれば削除
			if (filename0 != null && !("".equals(filename0))) {
				Path deletePath = Paths.get("src/main/resources/static/" + filename0);
				try {
					Files.deleteIfExists(deletePath);
					System.out.println("delete");
				} catch (IOException e) {
					e.printStackTrace();
					System.out.println("delete e");
				}
			}
			
			// 画像コピー
			filename = "img3/" + id + "/" + filename;
			try {
				Path path = Paths.get("src/main/resources/static/" + filename);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				System.out.println("fff");
			} catch (IOException e) {
				e.getStackTrace();
				System.out.println("fff e");
			}
			// filenameセット
			food.setFilename(filename);
		}
		
		System.out.println(food); 	// filename=・・・
		foodRepository.saveAndFlush(food);
		
		return "redirect:/pattern2/top";
	}
	
	
	@GetMapping("/pattern2/detail/{id}")
	public String imageDetail(@PathVariable Integer id, Model model) {
		System.out.println("/pattern2/detail/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get()); // Optionalから取得
		return "pattern2/detail";
	}
	
	@GetMapping("/pattern2/delete1/{id}")
	public String imageDelete1(@PathVariable Integer id, Model model) {
		System.out.println("/pattern2/delete1/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "pattern2/delete1";  
	}
	
	@PostMapping("/pattern2/remove1")
	@Transactional(readOnly = false)
	public String imageRemove1(
			@ModelAttribute("food") FoodEntity food) {
		System.out.println("/pattern2/remove1");
		int id = food.getId();
		System.out.println("id=" + id);
		foodRepository.deleteById(id);
		
		// ファイル削除
		System.out.println(food.getFilename());
		try {
			Path path = Paths.get("src/main/resources/static/" + food.getFilename());
//			Files.delete(path);
			Files.deleteIfExists(path);
		} catch (IOException e) {
			e.getStackTrace();
		}
		
		return "redirect:/pattern2/top";
	}
	
	@GetMapping("/pattern2/delete2/{id}")
	public String imageDelete2(@PathVariable Integer id, Model model) {
		System.out.println("/pattern2/delete2/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "pattern2/delete2";  
	}
	
	@PostMapping("/pattern2/remove2")
	@Transactional(readOnly = false)
	public String imageRemove2(
			@ModelAttribute("food") FoodEntity food) {
		System.out.println("/pattern2/remove2");
		int id = food.getId();
		System.out.println("id=" + id);
		foodRepository.deleteById(id);
		
		// ファイル削除
		System.out.println(food.getFilename());
		try {
			Path path = Paths.get("src/main/resources/static/" + food.getFilename());
//			Files.delete(path);
			Files.deleteIfExists(path);
		} catch (IOException e) {
			e.getStackTrace();
		}
		
		return "redirect:/pattern2/top";
	}
	
	@GetMapping("/pattern2/delete3/{id}")
	public String imageDelete3(@PathVariable Integer id, Model model) {
		System.out.println("/pattern2/delete3/{id}");
		System.out.println("id=" + id);
		Optional<FoodEntity> data = foodRepository.findById(id);
		model.addAttribute("food", data.get());
		return "pattern2/delete3";
	}
	
	@PostMapping("/pattern2/remove3")
	@Transactional(readOnly = false)
	public String imageRemove3(
			@ModelAttribute("food") FoodEntity food) {
		System.out.println("/pattern2/remove3");
		int id = food.getId();
		System.out.println("id=" + id);
		foodRepository.deleteById(id);
		
		// ファイル削除
		System.out.println(food.getFilename());
		try {
			Path path = Paths.get("src/main/resources/static/" + food.getFilename());
			System.out.println(path);
			System.out.println(Files.exists(path));
			Files.deleteIfExists(path);
		} catch (IOException e) {
			e.getStackTrace();
		}
		// ディレクトリ削除
		Path dirPath = Paths.get("src/main/resources/static/img3/" + id);
		System.out.println(dirPath);
		System.out.println(Files.exists(dirPath));
		if (Files.exists(dirPath)) {
			try {
				Files.deleteIfExists(dirPath);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		
		return "redirect:/pattern2/top";
	}
	
	
	@GetMapping("/pattern2/sampledata")
	public String imageSampledata(Model model) {
		System.out.println("/pattern3/sampledata");
		
		String[] genres = {"和食", "洋食", "中華", "その他"};
		for (int i = 1; i <= 10; i++) {
			LocalDate ld = LocalDate.of(2026, 12, i);
			String title = ld.toString();
			String genre = genres[(i - 1) % genres.length];
			String memo = ld.toString() + "_memo";
			FoodEntity f = new FoodEntity(ld, title, genre, memo);
			foodRepository.saveAndFlush(f);
		}
		
		return "redirect:/pattern2/top";
	}
}
