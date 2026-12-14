package com.asmj.marketplace.ai;

import com.asmj.marketplace.product.Product;
import com.asmj.marketplace.product.ProductRepository;
import com.asmj.marketplace.product.ProductStatus;
import com.asmj.marketplace.rental.RentalVehicle;
import com.asmj.marketplace.rental.RentalVehicleRepository;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MarketplaceShopSearchService {
    private final ProductRepository products;
    private final RentalVehicleRepository vehicles;
    private final GeminiQueryInterpreter interpreter;
    private final GeminiAiProperties properties;
    public MarketplaceShopSearchService(ProductRepository products, RentalVehicleRepository vehicles, GeminiQueryInterpreter interpreter, GeminiAiProperties properties) { this.products=products; this.vehicles=vehicles; this.interpreter=interpreter; this.properties=properties; }

    public ShopSearchResponse search(String request) {
        var intent=interpreter.interpret(request);
        if (isVehicleRequest(request, intent.keywords())) return searchVehicles(request, intent);
        List<Product> matches=products.findByStatusOrderByCreatedAtDesc(ProductStatus.ACTIVE).stream()
            .filter(p -> p.getPrice()!=null && p.getPrice().signum()>=0)
            .filter(p -> intent.minPrice()==null || p.getPrice().compareTo(intent.minPrice())>=0)
            .filter(p -> intent.maxPrice()==null || p.getPrice().compareTo(intent.maxPrice())<=0)
            .filter(p -> !StringUtils.hasText(intent.category()) || contains(p.getCategoryName(),intent.category()) || contains(p.getSubcategoryName(),intent.category()))
            .filter(p -> !StringUtils.hasText(intent.keywords()) || matchesText(p,intent.keywords()))
            .limit(Math.max(1,Math.min(properties.getMaxResults(),30))).toList();
        List<ShopSearchResponse.ProductResult> result=matches.stream().map(p -> new ShopSearchResponse.ProductResult(p.getId(),p.getName(),p.getDescription(),p.getCategoryName(),p.getPrice(),p.getImageUrl(),p.getVendorName(),"/products/"+p.getId())).toList();
        String message=result.isEmpty()?"I couldn't find an active matching product in ASMJ Shoppe right now. Try different keywords or a wider budget.":"I found "+result.size()+" matching product(s) currently listed on ASMJ Shoppe.";
        return new ShopSearchResponse(message,intent.keywords(),result,List.of(),"PRODUCT",intent.aiAssisted());
    }

    private ShopSearchResponse searchVehicles(String request, GeminiQueryInterpreter.SearchIntent intent) {
        String terms=normalizeVehicleTerms(request, intent.keywords());
        List<ShopSearchResponse.VehicleResult> result=vehicles.findByStatusOrderByCreatedAtDesc("APPROVED").stream()
            .filter(RentalVehicle::isEligible)
            .filter(v -> matchesVehicle(v, terms))
            .limit(Math.max(1,Math.min(properties.getMaxResults(),30)))
            .map(v -> new ShopSearchResponse.VehicleResult(v.getId(),safe(v.getMakeModel()),safe(v.getVehicleCategory())+(StringUtils.hasText(v.getVehicleSubcategory())?" · "+v.getVehicleSubcategory():""),v.getDescription(),v.getSeatingCapacity(),v.getBaseFare(),v.getPerKmRate(),v.getImageUrl(),v.getOwnerName(),"/rentals/"+v.getId()+"/book")).toList();
        String message=result.isEmpty()?"I couldn't find an eligible, approved rental vehicle matching that request on ASMJ Shoppe. Try a vehicle type or broader search.":"I found "+result.size()+" approved and eligible rental vehicle(s) on ASMJ Shoppe.";
        return new ShopSearchResponse(message,StringUtils.hasText(terms)?terms:"All eligible rental vehicles",List.of(),result,"RENTAL",intent.aiAssisted());
    }

    private boolean isVehicleRequest(String request, String interpreted) {
        String s=(safe(request)+" "+safe(interpreted)).toLowerCase(Locale.ROOT);
        return s.matches("(?s).*(\\b(vehicle|vehicles|car|cars|taxi|cab|suv|sedan|hatchback|bus|van|bike|motorcycle|rental|rent a|renting|travelling|travel)\\b).*" );
    }
    private String normalizeVehicleTerms(String request, String interpreted) {
        String s=(StringUtils.hasText(interpreted)?interpreted:request).toLowerCase(Locale.ROOT);
        s=s.replaceAll("\\b(show|find|search|looking|for|available|availability|vehicle|vehicles|car|cars|taxi|cab|rental|rent|a|the|please|me|on|asmj|shoppe|need|want|book|hire|with|driver)\\b", " ");
        return s.replaceAll("[^\\p{L}\\p{N} ]"," ").replaceAll("\\s+"," ").trim();
    }
    private boolean matchesVehicle(RentalVehicle v,String terms) {
        if(!StringUtils.hasText(terms)) return true;
        String hay=String.join(" ",safe(v.getMakeModel()),safe(v.getVehicleCategory()),safe(v.getVehicleSubcategory()),safe(v.getDescription()),safe(v.getOwnerName())).toLowerCase(Locale.ROOT);
        Set<String> tokens=java.util.Arrays.stream(terms.split("\\s+")).filter(t->t.length()>1).collect(Collectors.toSet());
        return tokens.isEmpty() || tokens.stream().anyMatch(hay::contains);
    }
    private boolean matchesText(Product p,String query){ String hay=String.join(" ",safe(p.getName()),safe(p.getDescription()),safe(p.getCategoryName()),safe(p.getSubcategoryName())).toLowerCase(Locale.ROOT); return java.util.Arrays.stream(query.toLowerCase(Locale.ROOT).split("\\s+")).filter(token -> token.length()>1).allMatch(hay::contains); }
    private String safe(String value){return value==null?"":value;}
    private boolean contains(String value,String q){return value!=null&&value.toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT));}
}
