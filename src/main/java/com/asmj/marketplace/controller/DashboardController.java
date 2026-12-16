package com.asmj.marketplace.controller;

import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.chat.VendorApplicationConversationRepository;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.model.VendorStatus;
import com.asmj.marketplace.repository.UserAccountRepository;
import com.asmj.marketplace.service.VendorManagementService;
import com.asmj.marketplace.order.*;
import com.asmj.marketplace.product.*;
import com.asmj.marketplace.rental.RentalBooking;
import com.asmj.marketplace.rental.RentalBookingRepository;
import com.asmj.marketplace.services.ServiceBooking;
import com.asmj.marketplace.services.ServiceBookingRepository;
import com.asmj.marketplace.tutor.TutorEngagement;
import com.asmj.marketplace.tutor.TutorEngagementRepository;
import com.asmj.marketplace.engagement.WishlistRepository;
import com.asmj.marketplace.engagement.RecentlyViewedRepository;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
 private final UserAccountRepository users; private final VendorManagementService vendorManagement; private final VendorApplicationConversationRepository applicationChats; private final MarketplaceOrderRepository orders; private final ProductRepository products; private final ProductReviewRepository reviews;
 private final RentalBookingRepository rentalBookings;
 private final ServiceBookingRepository serviceBookings;
 private final TutorEngagementRepository tutorEngagements;
 private final WishlistRepository wishlists;
 private final RecentlyViewedRepository recentlyViewed;
 public DashboardController(UserAccountRepository users,VendorManagementService vendorManagement,VendorApplicationConversationRepository applicationChats,MarketplaceOrderRepository orders,ProductRepository products,ProductReviewRepository reviews,RentalBookingRepository rentalBookings,ServiceBookingRepository serviceBookings,TutorEngagementRepository tutorEngagements,WishlistRepository wishlists,RecentlyViewedRepository recentlyViewed){this.users=users;this.vendorManagement=vendorManagement;this.applicationChats=applicationChats;this.orders=orders;this.products=products;this.reviews=reviews;this.rentalBookings=rentalBookings;this.serviceBookings=serviceBookings;this.tutorEngagements=tutorEngagements;this.wishlists=wishlists;this.recentlyViewed=recentlyViewed;}
 @GetMapping("/") public String home(){return "home";}
 @GetMapping("/dashboard") public String dashboard(Principal principal){UserAccount user=users.findByEmailIgnoreCase(principal.getName()).orElseThrow();if(user.getRole()==Role.ROLE_ADMIN)return "redirect:/admin/dashboard";if(user.getRole()==Role.ROLE_VENDOR)return user.getVendorStatus()==VendorStatus.APPROVED?"redirect:/vendor/dashboard":"redirect:/vendor/pending";if(user.getRole()==Role.ROLE_CUSTOMER)return "redirect:/customer/dashboard";return "redirect:/login?error";}
 @GetMapping("/admin/dashboard") public String adminDashboard(Model model){model.addAttribute("pageTitle","Admin dashboard");model.addAttribute("dashboardRole","ADMIN");model.addAttribute("dashboardSubtitle","A single view of marketplace health, approvals and operations.");model.addAttribute("totalVendors",vendorManagement.findVendors("ALL","").size());model.addAttribute("pendingVendors",vendorManagement.count(VendorStatus.PENDING));model.addAttribute("approvedVendors",vendorManagement.count(VendorStatus.APPROVED));model.addAttribute("rejectedVendors",vendorManagement.count(VendorStatus.REJECTED));model.addAttribute("suspendedVendors",vendorManagement.count(VendorStatus.SUSPENDED));model.addAttribute("totalOrders",orders.count());model.addAttribute("totalProducts",products.count());model.addAttribute("pendingReviews",reviews.findByStatusOrderByCreatedAtDesc(ProductReview.ReviewStatus.PENDING).size());return "dashboard";}
 @GetMapping("/vendor/dashboard") public String vendorDashboard(Principal principal,Model model){UserAccount user=users.findByEmailIgnoreCase(principal.getName()).orElseThrow();if(user.getVendorStatus()!=VendorStatus.APPROVED)return "redirect:/vendor/pending";List<MarketplaceOrder> vendorOrders=orders.findByVendorUserIdOrderByCreatedAtDesc(user.getId());List<Product> vendorProducts=products.findByVendorUserIdOrderByCreatedAtDesc(user.getId());BigDecimal completedSales=vendorOrders.stream().filter(o->o.getStatus()==OrderStatus.COMPLETED&&o.getPaymentStatus()==PaymentStatus.VERIFIED).map(MarketplaceOrder::getTotal).filter(v->v!=null).reduce(BigDecimal.ZERO,BigDecimal::add);long lowStock=vendorProducts.stream().filter(p->p.getStatus()==ProductStatus.ACTIVE&&p.getStockQuantity()!=null&&p.getStockQuantity()<=5).count();model.addAttribute("pageTitle","Vendor dashboard");model.addAttribute("dashboardRole","VENDOR");model.addAttribute("dashboardSubtitle","Your business activity, customer orders and marketplace tools.");model.addAttribute("vendorOrderCount",vendorOrders.size());model.addAttribute("vendorProductCount",vendorProducts.size());model.addAttribute("lowStockCount",lowStock);model.addAttribute("completedSales",completedSales);
 model.addAttribute("pendingVendorOrders",vendorOrders.stream().filter(o->o.getStatus()==OrderStatus.PLACED).count());
 model.addAttribute("activeVendorOrders",vendorOrders.stream().filter(o->o.getStatus()==OrderStatus.ACCEPTED||o.getStatus()==OrderStatus.PROCESSING||o.getStatus()==OrderStatus.READY_FOR_PICKUP||o.getStatus()==OrderStatus.OUT_FOR_DELIVERY).count());
 model.addAttribute("completedVendorOrders",vendorOrders.stream().filter(o->o.getStatus()==OrderStatus.COMPLETED).count());
 model.addAttribute("cancelledVendorOrders",vendorOrders.stream().filter(o->o.getStatus()==OrderStatus.CANCELLED).count());
 List<ProductReview> vendorReviews=reviews.findByVendorUserIdOrderByCreatedAtDesc(user.getId()).stream().filter(r->r.getStatus()==ProductReview.ReviewStatus.APPROVED).toList();
 model.addAttribute("vendorReviewCount",vendorReviews.size());model.addAttribute("vendorAverageRating",vendorReviews.stream().mapToInt(ProductReview::getRating).average().orElse(0));
 model.addAttribute("recentVendorOrders",vendorOrders.stream().limit(5).toList());return "dashboard";}
 @GetMapping("/customer/dashboard") public String customerDashboard(Principal principal,Model model){
  UserAccount user=users.findByEmailIgnoreCase(principal.getName()).orElseThrow();
  List<MarketplaceOrder> customerOrders=orders.findByCustomerUserIdOrderByCreatedAtDesc(user.getId());
  List<RentalBooking> customerRentals=rentalBookings.findByCustomerUserIdOrderByCreatedAtDesc(user.getId());
  List<ServiceBooking> customerServiceBookings=serviceBookings.findByCustomerEmailOrderByCreatedAtDesc(user.getEmail());
  List<TutorEngagement> customerTutorRequests=tutorEngagements.findByParentUserIdOrderByUpdatedAtDesc(user.getId());
  var savedItems=wishlists.findByCustomerUserIdOrderByCreatedAtDesc(user.getId());
  var viewedItems=recentlyViewed.findTop30ByCustomerUserIdOrderByViewedAtDesc(user.getId());
  model.addAttribute("pageTitle","Customer dashboard");
  model.addAttribute("dashboardRole","CUSTOMER");
  model.addAttribute("dashboardSubtitle","Your orders, bookings, learning and marketplace activity in one place.");
  model.addAttribute("customerOrderCount",customerOrders.size());
  model.addAttribute("customerPendingOrderCount",customerOrders.stream().filter(o->o.getStatus()==OrderStatus.PLACED).count());
  model.addAttribute("customerActiveOrderCount",customerOrders.stream().filter(o->o.getStatus()==OrderStatus.ACCEPTED||o.getStatus()==OrderStatus.PROCESSING||o.getStatus()==OrderStatus.READY_FOR_PICKUP||o.getStatus()==OrderStatus.OUT_FOR_DELIVERY).count());
  model.addAttribute("customerRentalCount",customerRentals.size());
  model.addAttribute("customerServiceBookingCount",customerServiceBookings.size());
  model.addAttribute("customerTutorRequestCount",customerTutorRequests.size());
  model.addAttribute("customerWishlistCount",savedItems.size());
  model.addAttribute("customerRecentlyViewedCount",viewedItems.size());
  model.addAttribute("recentCustomerOrders",customerOrders.stream().limit(5).toList());
  model.addAttribute("recentCustomerRentals",customerRentals.stream().limit(3).toList());
  model.addAttribute("recentCustomerServiceBookings",customerServiceBookings.stream().limit(3).toList());
  model.addAttribute("recentCustomerTutorRequests",customerTutorRequests.stream().limit(3).toList());
  return "dashboard";
 }
 @GetMapping({"/vendor/pending","/vendor/application-chat"}) public String vendorPending(Principal principal,Model model){UserAccount user=users.findByEmailIgnoreCase(principal.getName()).orElseThrow();model.addAttribute("vendorStatus",user.getVendorStatus());model.addAttribute("applicationChat",applicationChats.findByVendorUserId(user.getId()).orElse(null));return "vendor/pending";}
}
