package com.example.demo.csv;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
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

import com.example.demo.DiaryEntity;
import com.example.demo.DiaryRepository;

@Controller
public class CsvController {
	
	@Autowired
	DiaryRepository repository;
	
	// 2026/06/16
	@GetMapping("/csv/list")
	public String csv(
			Model model) {
		System.out.println("/csv/list");
		
		List<DiaryEntity> list = repository.findAll();
		model.addAttribute("list", list);
		return "csv/list";
	}	
	
	
	// ----- download ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	
	// 2026/06/16
	@GetMapping("/download1")
	public String download1(Model model) {
		System.out.println("/download1");
		List<DiaryEntity> list = repository.findAll();
		
		LocalDateTime datetime = LocalDateTime.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
		
		// 2026/12/06修正
		//String dirpath = "C:\\Users\\watanabe-senri\\";
		//String dirpath = "C:\\Users\\watan\\";
		String userHome = System.getProperty("user.home");
		System.out.println("userHome=" + userHome);
		String filename = "download" + "_" + datetime.format(formatter) + ".csv";
		System.out.println("filename=" + filename);
		String filepath = userHome + File.separator + filename;
		System.out.println("filepath=" + filepath);
		
		Charset cs = Charset.forName("Shift_JIS");	// 文字セット
		
		String line;
		try (BufferedWriter bw = new BufferedWriter(
				new FileWriter(filepath, cs))) {	// 文字セット指定
			line = String.join(",",
					"id",
					"date",
					"title",
					"memo",
					"category",
					"type"
					);
			bw.write(line);
			bw.newLine();	// 改行
			for (DiaryEntity entity : list) {
				System.out.println(entity.getType());
				line = String.join(",",
						entity.getId().toString(),
						entity.getDate().toString(),
						entity.getTitle(),
						entity.getMemo(),
						entity.getCategory(),
//						entity.getType().toString()
						entity.getType().toString().replace(", ", "、")	// 「, 」を「、」に変換
						);
				System.out.println(line);
				bw.write(line);
				bw.newLine();
			}
		} catch (IOException e) {
			System.err.println(e);
			e.printStackTrace();
			System.out.println(e.getMessage());
		}
		return "redirect:/csv/list";
	}
	
	
	// ----- upload ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	
	// 2026/06/16
	// 直接指定したファイルをインポート
	@GetMapping("/upload1")
	public String upload1(Model model) {
		System.out.println("/upload1");
		
		String userHome = System.getProperty("user.home");
		System.out.println("userHome=" + userHome);
		String filepath = userHome + File.separator + "download_20261206-133825.csv";
		System.out.println(filepath);
		
		Charset cs = Charset.forName("Shift_JIS");	// 文字セット
		
		List<DiaryEntity> list = new ArrayList<>();
		String line;
		try (BufferedReader br = new BufferedReader(
				new FileReader(filepath, cs))) {
			line = br.readLine();	// 先頭行読み飛ばし
			while ((line = br.readLine()) != null) {
//				System.out.println(line);
				String[] strs = line.split(",");
				DiaryEntity entity = new DiaryEntity();
				
				if ("".equals(strs[0])) {
					strs[0] = "0";	// 仮置き
				}
				Integer id = Integer.parseInt(strs[0]);
				Optional<DiaryEntity> opt = repository.findById(id);
				if (opt.isPresent()) { 		// idが存在していれば、上書き
					entity.setId(id);
				} else {					// idが存在していなければ、新規作成
					entity.setId(null);
				}
				entity.setDate(toLocalDate(strs[1]));
				entity.setTitle(strs[2]);
				entity.setMemo(strs[3]);
				entity.setCategory(strs[4]);
				//entity.setType(Arrays.asList(strs[5].replace("[", "").replace("]", "").split(",")));
				entity.setType(Arrays.asList(strs[5].replace("[", "").replace("]", "").split("、")));
				System.out.println(entity);
				repository.saveAndFlush(entity);
				list.add(entity);
			}
		} catch (IOException e) {
			System.err.println(e);
			e.printStackTrace();
			System.out.println(e.getMessage());
		}
		
		System.out.println(list);
		return "redirect:/csv/list";
	}
	
	// String→LocalDate
	public LocalDate toLocalDate(String str) {
		LocalDate date = null;
		try {
			date = LocalDate.parse(str);
		} catch(DateTimeParseException e) {
			e.printStackTrace();
		}
		return date;
	}
	
	// 2026/06/16
	@PostMapping("/upload2")
	public String upload2(
				@RequestParam("file") MultipartFile file,
				Model model) {
		System.out.println("/upload2");
		
		Charset cs = Charset.forName("Shift_JIS");	// 文字セット
		
		List<DiaryEntity> list = new ArrayList<>();
		String line;
		try (BufferedReader br = new BufferedReader(
				new InputStreamReader(file.getInputStream(), cs))) {
			line = br.readLine();	// 先頭行読み飛ばし
			while ((line = br.readLine()) != null) {
//					System.out.println(line);
				String[] strs = line.split(",");
				DiaryEntity entity = new DiaryEntity();
				
				if ("".equals(strs[0])) {
					strs[0] = "0";	// 仮置き
				}
				Integer id = Integer.parseInt(strs[0]);
				Optional<DiaryEntity> opt = repository.findById(id);
				if (opt.isPresent()) { 		// idが存在していれば、上書き
					entity.setId(id);
				} else {					// idが存在していなければ、新規作成
					entity.setId(null);
				}
				entity.setDate(toLocalDate(strs[1]));
				entity.setTitle(strs[2]);
				entity.setMemo(strs[3]);
				entity.setCategory(strs[4]);
				//entity.setType(Arrays.asList(strs[5].replace("[", "").replace("]", "").split(",")));
				entity.setType(Arrays.asList(strs[5].replace("[", "").replace("]", "").split("、")));
				System.out.println(entity);
				repository.saveAndFlush(entity);
				list.add(entity);
			}
		} catch (IOException e) {
			System.err.println(e);
			e.printStackTrace();
			System.out.println(e.getMessage());
		}
		
		System.out.println(list);
		return "redirect:/csv/list";
	}
	
	
//	アップロード
//	https://qiita.com/zabo/items/b6707c75ed9115f00fbf
	
//	ダウンロード
//	https://qiita.com/crml1206/items/7166d3ffbd5cf2152eec
//	https://nainaistar.hatenablog.com/entry/2021/10/21/120000
//	https://zenn.dev/ooooomu/articles/f746649b30813d
//	https://qiita.com/macha_7/items/11dc7a65b96d00c4cbcb
	
//	https://qiita.com/t-iguchi/items/75c879fc9a3423c511cb
//	https://qiita.com/yo1000/items/050c5c47daabf7a10e10
//	https://qiita.com/t-iguchi/items/75c879fc9a3423c511cb
		
//		https://zenn.dev/ooooomu/articles/f746649b30813d
	
	
//	https://ittrip.xyz/java/spring-boot-file-upload-download
	
//	https://memory-lovers.blog/entry/2016/05/20/005755
	
//	https://saycon.co.jp/portal-for-newcomer/spring-boot/webtips/pdf-csv-download
//	プロジェクトのルートに
	
	
	@GetMapping("/csv/write")
	public String write(Model model) {
		System.out.println("/csv/write");
		DiaryEntity entity = new DiaryEntity();
		model.addAttribute("form", entity);
		System.out.println(entity);
		return "csv/write";
	}
	
	@PostMapping("/csv/insert")
	@Transactional(readOnly = false)
	public String insert(
			@ModelAttribute("form") @Validated DiaryEntity entity,
			BindingResult result, 
			Model model) {
		System.out.println("/csv/insert");
		System.out.println(entity);
		if (result.hasErrors()) {
			if (entity.getId() == null) { // IDが未設定の場合
				return "csv/write";
			} else { // IDが設定されている場合
				return "csv/update";
			}
		}
		repository.saveAndFlush(entity);
		return "redirect:/csv/list";
	}
	
	@GetMapping("/csv/detail/{id}")
	public String detail(@PathVariable Integer id, Model model) {
		System.out.println("/csv/detail/{id}");
		System.out.println("id=" + id);
		Optional<DiaryEntity> data = repository.findById(id);
		model.addAttribute("form", data.get()); // Optionalから取得
		return "csv/detail";
	}
	
	@GetMapping("/csv/update/{id}")
	public String update(
			@PathVariable Integer id, Model model) {
		System.out.println("/csv/update/{id}");
		System.out.println("id=" + id);
		Optional<DiaryEntity> data = repository.findById(id);
		model.addAttribute("form", data.get());
		return "csv/update";  
	}
	
	@GetMapping("/csv/delete/{id}")
	public String delete(@PathVariable Integer id, Model model) {
		System.out.println("/csv/delete/{id}");
		Optional<DiaryEntity> data = repository.findById(id);
		model.addAttribute("form", data.get());
		return "csv/delete";  
	}
	
	@PostMapping("/csv/remove")
	@Transactional(readOnly = false)
	public String remove(
			@ModelAttribute("form") DiaryEntity entity) {
		System.out.println("/csv/remove");
		int id = entity.getId();
		System.out.println("id=" + id);
		repository.deleteById(id);
		return "redirect:/csv/list";
	}
	
	@GetMapping("/csv/search")
	public String search(
			@RequestParam("keyword") String key, Model model) {
		System.out.println("/csv/search");
		System.out.println("keyword=" + key);
		List<DiaryEntity> list = repository.findByTitleLike("%" + key + "%");
		model.addAttribute("list", list);
		model.addAttribute("keyword", key);	// 2026/10/26 検索欄の初期値追加
		return "csv/list";
	}
	
}
