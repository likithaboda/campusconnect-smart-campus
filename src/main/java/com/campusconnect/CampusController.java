package com.campusconnect;
import java.util.*;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class CampusController {
    private static final Map<String,String> LABELS=Map.of("lost","Lost & Found","complaints","Complaints","events","Campus Events","notices","Notice Board");
    private final CampusRecordRepository records;
    private final CampusUserRepository users;
    private final EventSignupRepository signups;
    private final PasswordEncoder encoder;
    public CampusController(CampusRecordRepository records,CampusUserRepository users,EventSignupRepository signups,PasswordEncoder encoder) {
        this.records=records;this.users=users;this.signups=signups;this.encoder=encoder;
    }
    @GetMapping("/login") String login(){return "login";}
    @GetMapping("/register") String register(){return "register";}
    @PostMapping("/register") String registerUser(@RequestParam String username,@RequestParam String password,RedirectAttributes flash){
        username=username.trim().toLowerCase(Locale.ROOT);
        if(!username.matches("[a-z0-9._-]{3,40}")||username.equals("admin")||password.length()<8||password.length()>72||password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72){
            flash.addFlashAttribute("message","Use a 3–40 character username and an 8–72 byte password.");return "redirect:/register";}
        if(users.existsById(username)){flash.addFlashAttribute("message","Username already exists.");return "redirect:/register";}
        users.save(new CampusUser(username,encoder.encode(password),"STUDENT"));
        flash.addFlashAttribute("message","Account created. Sign in to continue.");return "redirect:/login";
    }
    private void base(Model model,Principal p,HttpServletRequest req){
        model.addAttribute("username",p.getName());model.addAttribute("admin",req.isUserInRole("ADMIN"));
    }
    @GetMapping("/") String dashboard(Model m,Principal p,HttpServletRequest req){
        base(m,p,req);
        m.addAttribute("lostCount",records.countByModule("lost"));
        m.addAttribute("complaintCount",req.isUserInRole("ADMIN")?records.countByModule("complaints"):records.findByModuleAndOwnerOrderByCreatedAtDesc("complaints",p.getName()).size());
        m.addAttribute("eventCount",records.countByModule("events"));m.addAttribute("noticeCount",records.countByModule("notices"));
        return "dashboard";
    }
    @GetMapping("/module/{module}") String module(@PathVariable String module,@RequestParam(defaultValue="") String q,Model m,Principal p,HttpServletRequest req){
        validateModule(module);base(m,p,req);boolean admin=req.isUserInRole("ADMIN");
        var list=module.equals("complaints")&&!admin?records.findByModuleAndOwnerOrderByCreatedAtDesc(module,p.getName()):records.findByModuleOrderByCreatedAtDesc(module);
        String search=q.trim().toLowerCase(Locale.ROOT);
        m.addAttribute("records",list.stream().filter(r->(r.title+" "+r.location+" "+r.description).toLowerCase(Locale.ROOT).contains(search)).toList());
        m.addAttribute("module",module);m.addAttribute("label",LABELS.get(module));m.addAttribute("q",q);
        m.addAttribute("joined",signups.findByUsername(p.getName()).stream().map(e->e.eventId).toList());
        m.addAttribute("canCreate",admin||module.equals("lost")||module.equals("complaints"));
        return "module";
    }
    @PostMapping("/module/{module}/create") String create(@PathVariable String module,@RequestParam String title,@RequestParam String location,@RequestParam String description,@RequestParam(defaultValue="Found") String type,Principal p,HttpServletRequest req,RedirectAttributes flash){
        validateModule(module);
        if((module.equals("events")||module.equals("notices"))&&!req.isUserInRole("ADMIN"))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if(!valid(title,120)||!valid(location,120)||!valid(description,1000)){flash.addFlashAttribute("message","Complete all fields within their character limits.");return "redirect:/module/"+module;}
        String status=switch(module){case "lost" -> type.equals("Lost")?"Lost":"Found";case "complaints" -> "Open";case "events" -> "Upcoming";default -> "Published";};
        records.save(new CampusRecord(module,title.trim(),location.trim(),description.trim(),status,p.getName()));
        flash.addFlashAttribute("message","Report saved.");return "redirect:/module/"+module;
    }
    @PostMapping("/claim/{id}") String claim(@PathVariable Long id,Principal p,RedirectAttributes flash){
        CampusRecord r=get(id);
        if(!r.module.equals("lost")||!r.status.equals("Found")||r.owner.equals(p.getName())||r.claimedBy!=null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        r.claimedBy=p.getName();r.status="Claim pending";records.save(r);
        flash.addFlashAttribute("message","Claim submitted for admin review.");return "redirect:/module/lost";
    }
    @PostMapping("/join/{id}") String join(@PathVariable Long id,Principal p,RedirectAttributes flash){
        CampusRecord r=get(id);if(!r.module.equals("events")||!r.status.equals("Upcoming"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if(!signups.existsByEventIdAndUsername(id,p.getName()))signups.save(new EventSignup(id,p.getName()));
        flash.addFlashAttribute("message","Event registration confirmed.");return "redirect:/module/events";
    }
    @PostMapping("/admin/status/{id}") String update(@PathVariable Long id,@RequestParam String status,RedirectAttributes flash){
        CampusRecord r=get(id);
        Set<String> allowed=switch(r.module){case "lost"->Set.of("Recovered","Found","Lost");case "complaints"->Set.of("Open","In progress","Resolved");case "events"->Set.of("Upcoming","Closed");default->Set.of("Published","Archived");};
        if(!allowed.contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if(r.module.equals("lost")&&!status.equals("Recovered"))r.claimedBy=null;
        r.status=status;records.save(r);flash.addFlashAttribute("message","Status updated.");return "redirect:/module/"+r.module;
    }
    private CampusRecord get(Long id){return records.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
    private void validateModule(String module){if(!LABELS.containsKey(module))throw new ResponseStatusException(HttpStatus.NOT_FOUND);}
    private boolean valid(String s,int length){return s!=null&&!s.isBlank()&&s.length()<=length;}
}
