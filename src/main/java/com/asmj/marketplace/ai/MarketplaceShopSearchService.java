package com.asmj.marketplace.ai;

import com.asmj.marketplace.product.Product;
import com.asmj.marketplace.product.ProductRepository;
import com.asmj.marketplace.product.ProductStatus;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MarketplaceShopSearchService {
    private final ProductRepository products; private final GeminiQueryInterpreter interpreter; private final GeminiAiProperties properties;
    public MarketplaceShopSearchService(ProductRepository products, GeminiQueryInterpreter interpreter, GeminiAiProperties properties){this.products=products;this.interpreter=interpreter;this.properties=properties;}
    public ShopSearchResponse search(String request){
        var intent=interpreter.interpret(request);
        List<Product> matches=products.findTop500ByStatusOrderByCreatedAtDesc(ProductStatus.ACTIVE).stream()
            .filter(p -> p.getPrice()!=null && p.getPrice().signum()>=0)
            .filter(p -> intent.minPrice()==null || p.getPrice().compareTo(intent.minPrice())>=0)
            .filter(p -> intent.maxPrice()==null || p.getPrice().compareTo(intent.maxPrice())<=0)
            .filter(p -> !StringUtils.hasText(intent.category()) || contains(p.getCategoryName(),intent.category()) || contains(p.getSubcategoryName(),intent.category()))
            .filter(p -> !StringUtils.hasText(intent.keywords()) || matchesText(p,intent.keywords()))
            .limit(Math.max(1,Math.min(properties.getMaxResults(),30))).toList();
        List<ShopSearchResponse.ProductResult> result=matches.stream().map(p -> new ShopSearchResponse.ProductResult(p.getId(),p.getName(),p.getDescription(),p.getCategoryName(),p.getPrice(),p.getImageUrl(),p.getVendorName(),"/products/"+p.getId())).toList();
        String message=result.isEmpty()?"I couldn't find an active matching product in ASMJ Shoppe right now. Try different keywords or a wider budget.":"I found "+result.size()+" matching product(s) currently listed on ASMJ Shoppe.";
        return new ShopSearchResponse(message,intent.keywords(),result,intent.aiAssisted());
    }
    private boolean matchesText(Product p,String query){
        String haystack=String.join(" ", safe(p.getName()),safe(p.getDescription()),safe(p.getCategoryName()),safe(p.getSubcategoryName())).toLowerCase(Locale.ROOT);
        return java.util.Arrays.stream(query.toLowerCase(Locale.ROOT).split("\\s+")).filter(token -> token.length()>1).allMatch(haystack::contains);
    }
    private String safe(String value){return value==null?"":value;}
    private boolean contains(String value,String q){return value!=null&&value.toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT));}
}
