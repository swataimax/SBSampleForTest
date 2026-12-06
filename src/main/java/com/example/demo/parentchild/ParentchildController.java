package com.example.demo.parentchild;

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

@Controller
public class ParentchildController {
	// ----- パターン３ ----- ----- ----- ----- ----- ----- ----- ----- ----- -----
	// 2026/06/20
	
	@Autowired
	TeamRepository teamRepository;
	
	@Autowired
	PlayerRepository playerRepository;
	
	@GetMapping("/teamList")
	public String teamList(Model model) {
		System.out.println("/teamList");
		List<TeamEntity> list = teamRepository.findAll();
		model.addAttribute("list", list);
//		System.out.println(list);
		List<PlayerEntity> playerlist = playerRepository.findAll();
		model.addAttribute("playerlist", playerlist);
//		System.out.println(playerlist);
		return "parentchild/teamList";
	}
	
	@GetMapping("/teamWrite")
	public String teamWrite(Model model) {
		System.out.println("/teamWrite");
		model.addAttribute("team", new TeamEntity());
		return "parentchild/teamWrite";
	}
	
	@PostMapping("/teamInsert")
	@Transactional(readOnly = false)
	public String teamInsert(
			@ModelAttribute("team") TeamEntity team,
			Model model) {
		System.out.println("/teamInsert");
		System.out.println(team);
		teamRepository.saveAndFlush(team);
		return "redirect:/teamList";
	}
	
	@GetMapping("/teamDetail/{teamid}")
	public String teamDetail(
			@PathVariable Integer teamid,
			Model model) {
		System.out.println("/teamDetail/{teamid}");
		System.out.println("teamid=" + teamid);
		Optional<TeamEntity> data = teamRepository.findById(teamid);
		model.addAttribute("team", data.get()); // Optionalから取得
		
		// player一覧表示用
		List<PlayerEntity> list = playerRepository.findByTeamid(teamid);
		model.addAttribute("list", list);
		return "parentchild/teamDetail";
	}
	
	@GetMapping("/teamUpdate/{teamid}")
	public String teamUpdate(
			@PathVariable Integer teamid,
			Model model) {
		System.out.println("/teamUpdate/{teamid}");
		System.out.println("teamid=" + teamid);
		Optional<TeamEntity> data = teamRepository.findById(teamid);
		TeamEntity team = data.get();
		model.addAttribute("team", team);
		return "parentchild/teamUpdate";
	}
	
	@GetMapping("/teamDelete/{teamid}")
	public String teamDelete(
			@PathVariable Integer teamid,
			Model model) {
		System.out.println("/dishDelete/{teamid}");
		System.out.println("teamid=" + teamid);
		Optional<TeamEntity> data = teamRepository.findById(teamid);
		model.addAttribute("team", data.get());
		return "parentchild/teamDelete";
	}
	
	@PostMapping("/teamRemove")
	@Transactional(readOnly = false)
	public String teamRemove(
			@ModelAttribute("team") TeamEntity team) {
		System.out.println("/teamRemove");
		int teamid = team.getTeamid();
		teamRepository.deleteById(teamid);
		return "redirect:/teamList";
	}
	
	@GetMapping("/playerWrite/{teamid}")
	public String teamWrite(
			@PathVariable Integer teamid,
			Model model) {
		System.out.println("/playerWrite/{teamid}");
		System.out.println("teamid=" + teamid);
		PlayerEntity player = new PlayerEntity();
		player.setTeamid(teamid);
		System.out.println(player);
		model.addAttribute("player", player);
		return "parentchild/playerWrite";
	}
	
	@PostMapping("/playerInsert")
	@Transactional(readOnly = false)
	public String playerInsert(
			@ModelAttribute("player") PlayerEntity player,
			Model model) {
		System.out.println("/playerInsert");
		System.out.println(player);
		playerRepository.saveAndFlush(player);
		return "redirect:/teamDetail/" + player.getTeamid();
	}
	
	@GetMapping("/playerDetail/{playerid}")
	public String playerDetail(
			@PathVariable Integer playerid,
			Model model) {
		System.out.println("/playerDetail/{playerid}");
		System.out.println("playerid=" + playerid);
		Optional<PlayerEntity> data = playerRepository.findById(playerid);
		model.addAttribute("player", data.get()); // Optionalから取得
		return "parentchild/playerDetail";
	}
	
	@GetMapping("/playerUpdate/{playerid}")
	public String playerUpdate(
			@PathVariable Integer playerid,
			Model model) {
		System.out.println("/playerUpdate/{playerid}");
		System.out.println("playerid=" + playerid);
		Optional<PlayerEntity> data = playerRepository.findById(playerid);
		PlayerEntity player = data.get();
		model.addAttribute("player", player);
		return "parentchild/playerUpdate";
	}
	
	@GetMapping("/playerDelete/{playerid}")
	public String playerDelete(
			@PathVariable Integer playerid,
			Model model) {
		System.out.println("/playerDelete/{playerid}");
		System.out.println("playerid=" + playerid);
		Optional<PlayerEntity> data = playerRepository.findById(playerid);
		model.addAttribute("player", data.get());
		return "parentchild/playerDelete";
	}
	
	@PostMapping("/playerRemove")
	@Transactional(readOnly = false)
	public String playerRemove(
			@ModelAttribute("player") PlayerEntity player) {
		System.out.println("/playerRemove");
		int playerid = player.getPlayerid();
		playerRepository.deleteById(playerid);
		return "redirect:/teamDetail/" + player.getTeamid();
	}
	
	
	@GetMapping("/parentchild/sampledata")
	public String sampledata(Model model) {
		System.out.println("/sampledata");
		
		TeamEntity t1 = new TeamEntity("Team AAA", "aaaaa");
		TeamEntity t2 = new TeamEntity("Team BBB", "bbbbb");
		TeamEntity t3 = new TeamEntity("Team CCC", "ccccc");
		teamRepository.saveAndFlush(t1);
		teamRepository.saveAndFlush(t2);
		teamRepository.saveAndFlush(t3);
		
		PlayerEntity p11 = new PlayerEntity("Player A 1", "type1", t1.getTeamid());
		PlayerEntity p12 = new PlayerEntity("Player A 2", "type2", t1.getTeamid());
		PlayerEntity p13 = new PlayerEntity("Player A 3", "type3", t1.getTeamid());
		
		PlayerEntity p21 = new PlayerEntity("Player B 1", "type1", t2.getTeamid());
		PlayerEntity p22 = new PlayerEntity("Player B 2", "type2", t2.getTeamid());
		PlayerEntity p23 = new PlayerEntity("Player B 3", "type3", t2.getTeamid());
		PlayerEntity p24 = new PlayerEntity("Player B 4", "type4", t2.getTeamid());
		
		PlayerEntity p31 = new PlayerEntity("Player C 1", "type1", t3.getTeamid());
		PlayerEntity p32 = new PlayerEntity("Player C 2", "type2", t3.getTeamid());
		PlayerEntity p33 = new PlayerEntity("Player C 3", "type3", t3.getTeamid());
		PlayerEntity p34 = new PlayerEntity("Player C 4", "type4", t3.getTeamid());
		PlayerEntity p35 = new PlayerEntity("Player C 5", "type5", t3.getTeamid());
		
		playerRepository.saveAndFlush(p11);
		playerRepository.saveAndFlush(p12);
		playerRepository.saveAndFlush(p13);
		playerRepository.saveAndFlush(p21);
		playerRepository.saveAndFlush(p22);
		playerRepository.saveAndFlush(p23);
		playerRepository.saveAndFlush(p24);
		playerRepository.saveAndFlush(p31);
		playerRepository.saveAndFlush(p32);
		playerRepository.saveAndFlush(p33);
		playerRepository.saveAndFlush(p34);
		playerRepository.saveAndFlush(p35);
		
		return "redirect:/teamList";
	}
}
