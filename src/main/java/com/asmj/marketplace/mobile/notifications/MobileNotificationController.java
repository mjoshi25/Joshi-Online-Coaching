package com.asmj.marketplace.mobile.notifications;

import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.notification.MarketplaceNotification;
import com.asmj.marketplace.notification.NotificationService;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Authenticated notification feed for the ASMJ Shoppe Android application.
 * Every operation is scoped to the signed-in account.
 */
@RestController
@RequestMapping("/api/mobile/notifications")
public class MobileNotificationController {
    private final UserAccountRepository users;
    private final NotificationService notifications;

    public MobileNotificationController(UserAccountRepository users, NotificationService notifications) {
        this.users = users;
        this.notifications = notifications;
    }

    private UserAccount actor(Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return users.findByEmailIgnoreCase(principal.getName())
                .filter(UserAccount::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private Map<String, Object> view(MarketplaceNotification n) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", n.getId());
        item.put("title", n.getTitle());
        item.put("message", n.getMessage());
        item.put("targetType", n.getTargetType());
        item.put("targetId", n.getTargetId());
        item.put("read", n.isRead());
        item.put("createdAt", n.getCreatedAt());
        return item;
    }

    @GetMapping
    public Map<String, Object> list(Principal principal) {
        UserAccount user = actor(principal);
        List<Map<String, Object>> items = notifications.recent(user.getId()).stream().map(this::view).toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", items);
        result.put("unreadCount", notifications.unread(user.getId()));
        return result;
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(Principal principal) {
        return Map.of("unreadCount", notifications.unread(actor(principal).getId()));
    }

    @PostMapping("/{id}/read")
    public Map<String, Object> markRead(@PathVariable String id, Principal principal) {
        UserAccount user = actor(principal);
        MarketplaceNotification notification = notifications.owned(id, user.getId());
        notifications.markRead(notification);
        return Map.of("success", true, "unreadCount", notifications.unread(user.getId()));
    }

    @PostMapping("/read-all")
    public Map<String, Object> markAllRead(Principal principal) {
        UserAccount user = actor(principal);
        notifications.markAllRead(user.getId());
        return Map.of("success", true, "unreadCount", 0L);
    }
}
