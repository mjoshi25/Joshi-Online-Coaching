package com.asmj.marketplace.controller;

import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.complaints.OrderComplaintRepository;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.notification.*;
import com.asmj.marketplace.order.MarketplaceOrderRepository;
import com.asmj.marketplace.approval.ApprovalCaseRepository;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NotificationController {
 private final com.asmj.marketplace.rental.RentalBookingRepository rentalBookings;
 private final com.asmj.marketplace.rental.RentalVehicleRepository rentalVehicles;
 private final com.asmj.marketplace.rental.RentalDriverProfileRepository rentalDrivers;
 private final com.asmj.marketplace.shopadvertising.ShopAdvertisementRepository shopAdvertisements;
 private final NotificationService service; private final UserAccountRepository users; private final MarketplaceOrderRepository orders; private final ApprovalCaseRepository approvals; private final OrderComplaintRepository complaints; private final com.asmj.marketplace.advertising.AdCampaignRepository adCampaigns;
 public NotificationController(NotificationService service,UserAccountRepository users,MarketplaceOrderRepository orders,ApprovalCaseRepository approvals,OrderComplaintRepository complaints,com.asmj.marketplace.advertising.AdCampaignRepository adCampaigns,
  com.asmj.marketplace.rental.RentalBookingRepository rentalBookings,
  com.asmj.marketplace.rental.RentalVehicleRepository rentalVehicles,
  com.asmj.marketplace.rental.RentalDriverProfileRepository rentalDrivers,
  com.asmj.marketplace.shopadvertising.ShopAdvertisementRepository shopAdvertisements){
  this.rentalBookings=rentalBookings;this.rentalVehicles=rentalVehicles;this.rentalDrivers=rentalDrivers;this.shopAdvertisements=shopAdvertisements;this.service=service;this.users=users;this.orders=orders;this.approvals=approvals;this.complaints=complaints;this.adCampaigns=adCampaigns;}
 private UserAccount current(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow();}
 @GetMapping("/notifications") public String list(@RequestParam(required=false) String category,Principal p,Model m){
  UserAccount u=current(p);var all=service.recent(u.getId());
  String selected=(category==null||category.isBlank())?"ALL":category.trim().toUpperCase();
  var visible=all.stream().filter(n->"ALL".equals(selected)||selected.equalsIgnoreCase(n.getTargetType()==null?"OTHER":n.getTargetType())).toList();
  m.addAttribute("notifications",visible);m.addAttribute("unreadCount",service.unread(u.getId()));
  m.addAttribute("selectedCategory",selected);
  m.addAttribute("notificationCategories",java.util.List.of("ALL","ORDER","APPROVAL","COMPLAINT","RENTAL_BOOKING","RENTAL_VEHICLE","RENTAL_DRIVER","AD_CAMPAIGN","SHOP_ADVERTISEMENT","EMERGENCY_REQUEST","VENDOR_APPLICATION_CHAT","PRODUCT_CHAT","SERVICE_BOOKING","SERVICE_PROVIDER","TUTOR_CONNECT","TUTOR_BILL","TUTOR_CLASS"));
  return "notifications/index";
 }
 @GetMapping("/notifications/unread-count")
 @ResponseBody
 public java.util.Map<String,Long> unreadCount(Principal p) {
  return java.util.Map.of("unreadCount", service.unread(current(p).getId()));
 }
 @PostMapping("/notifications/read-all") public String readAll(Principal p){service.markAllRead(current(p).getId());return "redirect:/notifications";}
 @GetMapping("/notifications/{id}/open") public String open(@PathVariable String id,Principal p,RedirectAttributes ra){UserAccount u=current(p);MarketplaceNotification n=service.owned(id,u.getId());service.markRead(n);String type=n.getTargetType()==null?"":n.getTargetType().toUpperCase();String target=n.getTargetId();
  if("APPROVAL".equals(type)&&target!=null){var c=approvals.findById(target).orElse(null);if(c==null){ra.addFlashAttribute("errorMessage","This approval request is no longer available.");return "redirect:/notifications";}if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/approval-center/"+target;if(u.getId().equals(c.getOwnerUserId()))return "redirect:/my-approval-requests/"+target;return "auth/access-denied";}
  if("ORDER".equals(type)&&target!=null){var o=orders.findById(target).orElse(null);if(o==null){ra.addFlashAttribute("errorMessage","This order is no longer available.");return "redirect:/notifications";}if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/orders";if(u.getRole()==Role.ROLE_VENDOR&&u.getId().equals(o.getVendorUserId()))return "redirect:/vendor/orders";if(u.getRole()==Role.ROLE_CUSTOMER&&u.getId().equals(o.getCustomerUserId()))return "redirect:/customer/orders";return "auth/access-denied";}
  if("COMPLAINT".equals(type)&&target!=null){var c=complaints.findById(target).orElse(null);if(c==null){ra.addFlashAttribute("errorMessage","This complaint is no longer available.");return "redirect:/notifications";}if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/complaints";if(u.getRole()==Role.ROLE_VENDOR&&u.getId().equals(c.getVendorUserId()))return "redirect:/vendor/complaints";if(u.getRole()==Role.ROLE_CUSTOMER&&u.getId().equals(c.getCustomerUserId()))return "redirect:/customer/complaints";return "auth/access-denied";}
  if("VENDOR_APPLICATION_CHAT".equals(type)&&target!=null){if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/vendors/"+target;if(u.getRole()==Role.ROLE_VENDOR&&u.getId().equals(target))return "redirect:/vendor/pending";return "auth/access-denied";}
  if("AD_CAMPAIGN".equals(type)&&target!=null){var c=adCampaigns.findById(target).orElse(null);if(c==null){ra.addFlashAttribute("errorMessage","This advertisement is no longer available.");return "redirect:/notifications";}if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/advertising";if(u.getRole()==Role.ROLE_VENDOR&&u.getId().equals(c.getVendorUserId()))return "redirect:/vendor/advertising";return "auth/access-denied";}
  if("RENTAL_BOOKING".equals(type)&&target!=null){var b=rentalBookings.findById(target).orElse(null);if(b==null){ra.addFlashAttribute("errorMessage","This rental booking is no longer available.");return "redirect:/notifications";}if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/rentals";if(u.getRole()==Role.ROLE_VENDOR&&u.getId().equals(b.getOwnerUserId()))return "redirect:/vendor/rentals/bookings";if(u.getRole()==Role.ROLE_CUSTOMER&&u.getId().equals(b.getCustomerUserId()))return "redirect:/customer/rentals";if(u.getRole()==Role.ROLE_DRIVER&&u.getId().equals(b.getDriverUserId())){ra.addFlashAttribute("infoMessage","Driver trip details are available in the ASMJ Shoppe driver app.");return "redirect:/notifications";}return "auth/access-denied";}
  if("RENTAL_VEHICLE".equals(type)&&target!=null){var v=rentalVehicles.findById(target).orElse(null);if(v==null){ra.addFlashAttribute("errorMessage","This rental vehicle is no longer available.");return "redirect:/notifications";}if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/rentals";if(u.getRole()==Role.ROLE_VENDOR&&u.getId().equals(v.getOwnerUserId()))return "redirect:/vendor/rentals";return "auth/access-denied";}
  if("RENTAL_DRIVER".equals(type)&&target!=null){var d=rentalDrivers.findById(target).orElse(null);if(d==null){ra.addFlashAttribute("errorMessage","This driver profile is no longer available.");return "redirect:/notifications";}if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/rental-drivers";if(u.getRole()==Role.ROLE_VENDOR&&u.getId().equals(d.getOwnerUserId()))return "redirect:/vendor/rentals";if(u.getRole()==Role.ROLE_DRIVER&&u.getId().equals(d.getUserId())){ra.addFlashAttribute("infoMessage","Driver trip details are available in the ASMJ Shoppe driver app.");return "redirect:/notifications";}return "auth/access-denied";}
  if("SHOP_ADVERTISEMENT".equals(type)&&target!=null){var a=shopAdvertisements.findById(target).orElse(null);if(a==null){ra.addFlashAttribute("errorMessage","This shop advertisement is no longer available.");return "redirect:/notifications";}if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/shop-advertising";if(u.getRole()==Role.ROLE_VENDOR&&u.getId().equals(a.getVendorUserId()))return "redirect:/vendor/shop-advertising";return "auth/access-denied";}
  if("PRODUCT_CHAT".equals(type)&&target!=null)return "redirect:/chat/"+target;
  if("SERVICE_BOOKING".equals(type)&&target!=null){if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/services";if(u.getRole()==Role.ROLE_VENDOR)return "redirect:/provider/services";if(u.getRole()==Role.ROLE_CUSTOMER)return "redirect:/customer/service-bookings";return "auth/access-denied";}
  if("SERVICE_PROVIDER".equals(type)&&target!=null){if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/services";return "auth/access-denied";}
  if("TUTOR_CONNECT".equals(type)){if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/tutor-connect/applications";if(u.getRole()==Role.ROLE_CUSTOMER)return "redirect:/tutor-connect/enquiries";if(u.getRole()==Role.ROLE_VENDOR)return "redirect:/tutor-connect/enquiries";return "auth/access-denied";}
  if("TUTOR_BILL".equals(type)){if(u.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/tutor-connect/billing";if(u.getRole()==Role.ROLE_CUSTOMER)return "redirect:/tutor-connect/billing";if(u.getRole()==Role.ROLE_VENDOR)return "redirect:/tutor-connect/billing";return "auth/access-denied";}
  if("TUTOR_CLASS".equals(type)){if(u.getRole()==Role.ROLE_CUSTOMER)return "redirect:/tutor-connect/classroom";if(u.getRole()==Role.ROLE_VENDOR)return "redirect:/tutor-connect/classroom";return "auth/access-denied";}
  ra.addFlashAttribute("infoMessage","This notification does not have an available action page.");return "redirect:/notifications";
 }
}
