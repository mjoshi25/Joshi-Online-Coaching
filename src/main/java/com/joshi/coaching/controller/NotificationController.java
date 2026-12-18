package com.joshi.coaching.controller;

import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.notification.NotificationService;
import com.joshi.coaching.notification.CoachingNotification;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NotificationController {
    private final NotificationService notifications; private final UserAccountRepository users;
    public NotificationController(NotificationService n,UserAccountRepository u){notifications=n;users=u;}
    private UserAccount user(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow();}
    @GetMapping("/notifications") public String inbox(Principal p,Model m){UserAccount u=user(p);m.addAttribute("notifications",notifications.recent(u.getId()));m.addAttribute("unreadCount",notifications.unread(u.getId()));return "notifications/index";}
    @PostMapping("/notifications/{id}/read") public String read(@PathVariable String id,Principal p){notifications.markRead(notifications.owned(id,user(p).getId()));return "redirect:/notifications";}
    @PostMapping("/notifications/read-all") public String readAll(Principal p){notifications.markAllRead(user(p).getId());return "redirect:/notifications";}
}
