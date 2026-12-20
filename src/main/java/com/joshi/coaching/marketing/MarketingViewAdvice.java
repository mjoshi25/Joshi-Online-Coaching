package com.joshi.coaching.marketing;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
@ControllerAdvice
public class MarketingViewAdvice {
 @Value("${app.whatsapp.number:}") private String number;
 @Value("${app.whatsapp.message:Hello, I would like to know more about Joshi Online Coaching.}") private String message;
 @ModelAttribute("siteWhatsappLink")
 public String siteWhatsappLink(){
  String digits=number==null?"":number.replaceAll("[^0-9]","");
  if(digits.isBlank())return "";
  return "https://wa.me/"+digits+"?text="+java.net.URLEncoder.encode(message,java.nio.charset.StandardCharsets.UTF_8);
 }
}
