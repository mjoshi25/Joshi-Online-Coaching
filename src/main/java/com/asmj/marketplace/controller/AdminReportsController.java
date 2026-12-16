package com.asmj.marketplace.controller;

import com.asmj.marketplace.commission.*;
import com.asmj.marketplace.model.*;
import com.asmj.marketplace.order.*;
import com.asmj.marketplace.product.*;
import com.asmj.marketplace.repository.UserAccountRepository;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminReportsController {
 private static final ZoneId REPORT_ZONE=ZoneId.of("Asia/Kolkata");
 private static final long MAX_RANGE_DAYS=366;
 private final MarketplaceOrderRepository orders;
 private final CommissionLedgerRepository ledger;
 private final UserAccountRepository users;
 private final ProductRepository products;

 public AdminReportsController(MarketplaceOrderRepository o, CommissionLedgerRepository l,
        UserAccountRepository u, ProductRepository p){orders=o;ledger=l;users=u;products=p;}

 @GetMapping("/admin/reports")
 public String reports(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to, Model m){
    LocalDate end=to==null?LocalDate.now(REPORT_ZONE):to;
    LocalDate start=from==null?end.minusDays(29):from;
    if(start.isAfter(end)){m.addAttribute("errorMessage","Start date must not be after end date.");start=end.minusDays(29);}
    if(Duration.between(start.atStartOfDay(),end.plusDays(1).atStartOfDay()).toDays()>MAX_RANGE_DAYS){
        m.addAttribute("errorMessage","Please select a date range of 366 days or less.");start=end.minusDays(29);
    }
    List<MarketplaceOrder> range=rangeOrders(start,end);
    List<MarketplaceOrder> paid=range.stream().filter(o->o.getPaymentStatus()==PaymentStatus.VERIFIED&&o.getNetReceived().signum()>0).toList();
    List<MarketplaceOrder> completed=paid.stream().filter(o->o.getStatus()==OrderStatus.COMPLETED).toList();
    BigDecimal sales=completed.stream().map(o->(o.getTotal()==null?BigDecimal.ZERO:o.getTotal()).subtract(o.getMerchandiseRefunds()).max(BigDecimal.ZERO)).reduce(BigDecimal.ZERO,BigDecimal::add);
    List<CommissionLedger> ledgers=ledger.findByWeekStartBetweenOrderByWeekStartDesc(start,end);
    BigDecimal collected=ledgers.stream().filter(x->"PAID".equalsIgnoreCase(x.getStatus())).map(CommissionLedger::getCommissionAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add);
    BigDecimal outstanding=ledgers.stream().filter(x->!"PAID".equalsIgnoreCase(x.getStatus())).map(CommissionLedger::getCommissionAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add);
    Map<String,BigDecimal> vendorSales=new TreeMap<>();
    Map<String,Long> topProducts=new HashMap<>();
    Map<String,Long> orderStatuses=new TreeMap<>();
    Map<String,Long> paymentMethods=new TreeMap<>();
    Map<LocalDate,BigDecimal> dailySales=new TreeMap<>();
    for(MarketplaceOrder o:range){
        orderStatuses.merge(String.valueOf(o.getStatus()),1L,Long::sum);
        paymentMethods.merge(String.valueOf(o.getPaymentMethod()),1L,Long::sum);
        if(o.getStatus()==OrderStatus.COMPLETED&&o.getPaymentStatus()==PaymentStatus.VERIFIED){
            BigDecimal amount=(o.getTotal()==null?BigDecimal.ZERO:o.getTotal()).subtract(o.getMerchandiseRefunds()).max(BigDecimal.ZERO);
            vendorSales.merge(o.getVendorName()==null?"Vendor":o.getVendorName(),amount,BigDecimal::add);
            LocalDate day=o.getCreatedAt()==null?start:o.getCreatedAt().atZone(REPORT_ZONE).toLocalDate();
            dailySales.merge(day,amount,BigDecimal::add);
            if(o.getItems()!=null)for(OrderItem item:o.getItems())topProducts.merge(item.getProductName()==null?"Product":item.getProductName(),(long)Math.max(0,item.getQuantity()),Long::sum);
        }
    }
    m.addAttribute("from",start);m.addAttribute("to",end);
    m.addAttribute("ordersCount",range.size());m.addAttribute("paidOrdersCount",paid.size());m.addAttribute("completedSales",sales);
    Instant moneyFrom=start.atStartOfDay(REPORT_ZONE).toInstant(),moneyTo=end.plusDays(1).atStartOfDay(REPORT_ZONE).toInstant();
    List<PaymentTransaction> moneyRows=range.stream().flatMap(o->o.getPaymentTransactions()==null?java.util.stream.Stream.empty():o.getPaymentTransactions().stream())
        .filter(t->t.getRecordedAt()!=null&&!t.getRecordedAt().isBefore(moneyFrom)&&t.getRecordedAt().isBefore(moneyTo)).toList();
    BigDecimal paymentReceived=moneyRows.stream().filter(t->"PAYMENT".equalsIgnoreCase(t.getType())).map(PaymentTransaction::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add);
    BigDecimal refundsIssued=moneyRows.stream().filter(t->"REFUND".equalsIgnoreCase(t.getType())).map(PaymentTransaction::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add);
    m.addAttribute("paymentReceived",paymentReceived);m.addAttribute("refundsIssued",refundsIssued);
    m.addAttribute("netCustomerReceipts",paymentReceived.subtract(refundsIssued));m.addAttribute("moneyTransactionCount",moneyRows.size());
    m.addAttribute("collectedCommission",collected);m.addAttribute("outstandingCommission",outstanding);
    m.addAttribute("customerCount",users.countByRoleAndVendorStatus(Role.ROLE_CUSTOMER,VendorStatus.NOT_APPLICABLE));
    m.addAttribute("vendorCount",users.countByRoleAndVendorStatus(Role.ROLE_VENDOR,VendorStatus.APPROVED));
    m.addAttribute("productCount",products.count());m.addAttribute("vendorSales",vendorSales);
    m.addAttribute("topProducts",topProducts.entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue().reversed()).limit(10).toList());
    m.addAttribute("dailySales",dailySales);m.addAttribute("orderStatuses",orderStatuses);m.addAttribute("paymentMethods",paymentMethods);
    return "admin/reports";
 }

 @GetMapping("/admin/reports/export.csv")
 public void export(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,HttpServletResponse response)throws IOException{
    if(!validRange(from,to)){response.sendError(400,"Invalid report date range. Maximum range is 366 days.");return;}
    response.setContentType("text/csv;charset=UTF-8");response.setHeader("Content-Disposition","attachment; filename=asmj-marketplace-orders.csv");
    response.getOutputStream().write(new byte[]{(byte)0xEF,(byte)0xBB,(byte)0xBF});
    StringBuilder b=new StringBuilder("Order Number,Created At,Customer,Vendor,Status,Payment Method,Payment Status,Subtotal,Discount,Coupon,Delivery,Total,Payments Received,Refunds,Net Received\\r\\n");
    for(MarketplaceOrder o:rangeOrders(from,to)){
        b.append(csv(o.getOrderNumber())).append(',').append(csv(String.valueOf(o.getCreatedAt()))).append(',').append(csv(o.getCustomerName())).append(',').append(csv(o.getVendorName())).append(',').append(csv(String.valueOf(o.getStatus()))).append(',').append(csv(String.valueOf(o.getPaymentMethod()))).append(',').append(csv(String.valueOf(o.getPaymentStatus()))).append(',').append(csv(String.valueOf(o.getSubtotal()))).append(',').append(csv(String.valueOf(o.getDiscountAmount()))).append(',').append(csv(o.getCouponCode())).append(',').append(csv(String.valueOf(o.getDeliveryCharge()))).append(',').append(csv(String.valueOf(o.getTotal()))).append(',').append(csv(String.valueOf(o.getTotalPayments()))).append(',').append(csv(String.valueOf(o.getTotalRefunds()))).append(',').append(csv(String.valueOf(o.getNetReceived()))).append("\\r\\n");
    }
    response.getOutputStream().write(b.toString().getBytes(StandardCharsets.UTF_8));
 }

 @GetMapping("/admin/reports/payments.csv")
 public void paymentExport(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,HttpServletResponse response)throws IOException{
    if(!validRange(from,to)){response.sendError(400,"Invalid report date range. Maximum range is 366 days.");return;}
    Instant a=from.atStartOfDay(REPORT_ZONE).toInstant(),b=to.plusDays(1).atStartOfDay(REPORT_ZONE).toInstant();
    response.setContentType("text/csv;charset=UTF-8");response.setHeader("Content-Disposition","attachment; filename=asmj-shoppe-payments-refunds.csv");
    response.getOutputStream().write(new byte[]{(byte)0xEF,(byte)0xBB,(byte)0xBF});
    StringBuilder csv=new StringBuilder("Transaction Date,Order Number,Customer,Vendor,Type,Category,Method,Amount,Reference,Note,Recorded By,Proof URL\\r\\n");
    for(MarketplaceOrder o:rangeOrders(from,to))for(PaymentTransaction tx:(o.getPaymentTransactions()==null?List.<PaymentTransaction>of():o.getPaymentTransactions()))
        if(tx.getRecordedAt()!=null&&!tx.getRecordedAt().isBefore(a)&&tx.getRecordedAt().isBefore(b)){
            csv.append(csv(String.valueOf(tx.getRecordedAt()))).append(',').append(csv(o.getOrderNumber())).append(',').append(csv(o.getCustomerName())).append(',').append(csv(o.getVendorName())).append(',').append(csv(tx.getType())).append(',').append(csv(tx.getCategory())).append(',').append(csv(tx.getMethod())).append(',').append(csv(String.valueOf(tx.getAmount()))).append(',').append(csv(tx.getReference())).append(',').append(csv(tx.getNote())).append(',').append(csv(tx.getRecordedBy())).append(',').append(csv(tx.getProofUrl())).append("\\r\\n");
        }
    response.getOutputStream().write(csv.toString().getBytes(StandardCharsets.UTF_8));
 }

 private boolean validRange(LocalDate from,LocalDate to){return from!=null&&to!=null&&!from.isAfter(to)&&Duration.between(from.atStartOfDay(),to.plusDays(1).atStartOfDay()).toDays()<=MAX_RANGE_DAYS;}
 private List<MarketplaceOrder> rangeOrders(LocalDate from,LocalDate to){
    Instant a=from.atStartOfDay(REPORT_ZONE).toInstant(),b=to.plusDays(1).atStartOfDay(REPORT_ZONE).toInstant();
    return orders.findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(a,b);
 }
 private String csv(String s){if(s==null)return "\"\"";String safe=s.matches("^[\\s]*[=+@-].*")?"'"+s:s;return "\""+safe.replace("\"","\"\"")+"\"";}
}
