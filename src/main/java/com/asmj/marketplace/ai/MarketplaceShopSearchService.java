package com.asmj.marketplace.ai;

import com.asmj.marketplace.product.Product;
import com.asmj.marketplace.product.ProductRepository;
import com.asmj.marketplace.product.ProductStatus;
import com.asmj.marketplace.rental.RentalVehicle;
import com.asmj.marketplace.rental.RentalVehicleRepository;
import com.asmj.marketplace.rental.RentalBookingRepository;
import com.asmj.marketplace.rental.RentalBooking;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MarketplaceShopSearchService {
    private final ProductRepository products; private final RentalVehicleRepository vehicles; private final RentalBookingRepository bookings;
    private final GeminiQueryInterpreter interpreter; private final GeminiAiProperties properties;
    public MarketplaceShopSearchService(ProductRepository products, RentalVehicleRepository vehicles, RentalBookingRepository bookings, GeminiQueryInterpreter interpreter, GeminiAiProperties properties) {
        this.products=products; this.vehicles=vehicles; this.bookings=bookings; this.interpreter=interpreter; this.properties=properties;
    }
    public ShopSearchResponse search(String request) {
        var intent=interpreter.interpret(request);
        if ("RENTAL".equals(intent.module()) || isVehicleRequest(request,intent.keywords())) return searchVehicles(intent);
        List<Product> matches=products.findByStatusOrderByCreatedAtDesc(ProductStatus.ACTIVE).stream()
            .filter(p->p.getPrice()!=null&&p.getPrice().signum()>=0)
            .filter(p->intent.minPrice()==null||p.getPrice().compareTo(intent.minPrice())>=0)
            .filter(p->intent.maxPrice()==null||p.getPrice().compareTo(intent.maxPrice())<=0)
            .filter(p->!StringUtils.hasText(intent.category())||contains(p.getCategoryName(),intent.category())||contains(p.getSubcategoryName(),intent.category()))
            .filter(p->!StringUtils.hasText(intent.keywords())||matchesText(p,intent.keywords()))
            .limit(limit()).toList();
        List<ShopSearchResponse.ProductResult> result=matches.stream().map(p->new ShopSearchResponse.ProductResult(p.getId(),p.getName(),p.getDescription(),p.getCategoryName(),p.getPrice(),p.getImageUrl(),p.getVendorName(),"/products/"+p.getId())).toList();
        String msg=result.isEmpty()?"I couldn't find an active matching product in ASMJ Shoppe right now. Try different keywords or a wider budget.":"I found "+result.size()+" matching active product(s) on ASMJ Shoppe.";
        String follow=StringUtils.hasText(intent.keywords())?null:"What product or category are you looking for? You can also mention a brand or budget.";
        return new ShopSearchResponse(msg,intent.keywords(),result,List.of(),"PRODUCT",intent.aiAssisted(),follow,null);
    }
    private ShopSearchResponse searchVehicles(GeminiQueryInterpreter.SearchIntent intent) {
        String terms=removeVehicleLocation(intent.keywords(),intent.location()); LocalDate from=intent.pickupDate(),to=intent.returnDate()==null?from:intent.returnDate();
        List<ShopSearchResponse.VehicleResult> result=vehicles.findByStatusOrderByCreatedAtDesc("APPROVED").stream()
            .filter(RentalVehicle::isEligible)
            .filter(v->matchesVehicle(v,terms))
            .filter(v->intent.seats()==null||v.getSeatingCapacity()>=intent.seats())
            .filter(v->intent.maxPrice()==null||(v.getBaseFare()!=null&&v.getBaseFare().compareTo(intent.maxPrice())<=0))
            .filter(v->!StringUtils.hasText(intent.category())||contains(v.getVehicleCategory(),intent.category())||contains(v.getVehicleSubcategory(),intent.category()))
            .filter(v->from==null||!hasConfirmedOverlap(v.getId(),from,to==null?from:to))
            .limit(limit()).map(v->new ShopSearchResponse.VehicleResult(v.getId(),safe(v.getMakeModel()),safe(v.getVehicleCategory())+(StringUtils.hasText(v.getVehicleSubcategory())?" · "+v.getVehicleSubcategory():""),v.getDescription(),v.getSeatingCapacity(),v.getBaseFare(),v.getPerKmRate(),v.getImageUrl(),v.getOwnerName(),"/rentals/"+v.getId()+"/book")).toList();
        String msg=result.isEmpty()?"I couldn't find an eligible, approved rental vehicle matching those filters on ASMJ Shoppe. Try a broader vehicle type, fewer seats or a higher base-fare budget.":"I found "+result.size()+" approved and eligible rental vehicle(s) on ASMJ Shoppe.";
        String follow=null; if(!StringUtils.hasText(terms)&&intent.seats()==null)follow="What type of vehicle do you need—car, SUV, bike, van or bus?";
        else if(from==null)follow="Would you like to check availability for particular pickup and return dates?";
        String locationNote=StringUtils.hasText(intent.location())?"You mentioned "+intent.location()+". Vehicle listings in this version do not store a verified base-city field, so the city cannot yet be used to filter listings. Confirm pickup location with the vehicle owner before booking.":null;
        return new ShopSearchResponse(msg,StringUtils.hasText(terms)?terms:"All eligible rental vehicles",List.of(),result,"RENTAL",intent.aiAssisted(),follow,locationNote);
    }
    private boolean hasConfirmedOverlap(String vehicleId,LocalDate start,LocalDate end){
        return bookings.findByVehicleIdOrderByCreatedAtDesc(vehicleId).stream().filter(b->Set.of("CONFIRMED","IN_PROGRESS").contains(b.getStatus()))
            .anyMatch(b->{LocalDate s=b.getPickupDate(),e=b.getReturnDate()==null?s:b.getReturnDate();return s!=null&&e!=null&&!start.isAfter(e)&&!s.isAfter(end);});
    }
    static boolean isVehicleRequest(String request,String interpreted){String s=(safe(request)+" "+safe(interpreted)).toLowerCase(Locale.ROOT);return s.matches("(?s).*(\\b(vehicle|vehicles|car|cars|taxi|cab|suv|sedan|hatchback|bus|van|bike|motorcycle|rental|rent|rented|renting|hire|hiring)\\b).*" );}
    /**
     * Matches natural-language vehicle requests against the actual listing fields.
     * Generic words such as "vehicle" express rental intent, not a vehicle subtype,
     * so they must not exclude otherwise eligible listings.
     */
    private boolean matchesVehicle(RentalVehicle v,String terms){
        if(!StringUtils.hasText(terms))return true;
        String hay=String.join(" ",safe(v.getMakeModel()),safe(v.getVehicleCategory()),
            safe(v.getVehicleSubcategory()),safe(v.getDescription())).toLowerCase(Locale.ROOT);
        Set<String> tokens=vehicleSearchTerms(terms);
        // A generic vehicle request should show all eligible approved vehicle listings.
        if(tokens.isEmpty())return true;
        return tokens.stream().allMatch(token->{
            Set<String> aliases=vehicleAliases(token);
            return aliases.stream().anyMatch(hay::contains);
        });
    }
    static String removeVehicleLocation(String terms,String location){
        if(!StringUtils.hasText(terms))return "";
        String cleaned=terms;
        if(StringUtils.hasText(location)){
            cleaned=cleaned.replaceAll("(?i)\\b"+java.util.regex.Pattern.quote(location.trim())+"\\b"," ");
        }
        // A city can occasionally leak into Gemini's keywords even when the location
        // field is populated incorrectly or omitted. Remove a trailing destination phrase.
        cleaned=cleaned.replaceAll("(?i)\\b(?:to|in|near|around)\\s+[\\p{L}][\\p{L} .'-]{1,45}$"," ");
        return cleaned.replaceAll("\\s+"," ").trim();
    }
    static Set<String> vehicleSearchTerms(String terms){
        if(!StringUtils.hasText(terms))return Set.of();
        return java.util.Arrays.stream(terms.toLowerCase(Locale.ROOT).split("\\s+"))
            .map(t->t.replaceAll("[^\\p{L}\\p{N}-]",""))
            .filter(t->t.length()>1)
            .filter(t->!Set.of("vehicle","vehicles","automobile","automobiles","transport","transportation",
                "need","want","looking","find","search","available","please","book","hire","rent","rental",
                "travel","travelling","traveling","trip","journey","go","going","get","take",
                "assist","assistance","help","helping","support","guide","guidance","on","about","regarding",
                "for","the","a","an","me","i","to","with").contains(t))
            .collect(Collectors.toSet());
    }
    private Set<String> vehicleAliases(String token){
        if(Set.of("car","cars","auto","automobile","automobiles","sedan","sedans","suv","suvs",
            "hatchback","hatchbacks").contains(token))
            return Set.of("car","cars","auto","automobile","automobiles","sedan","suv","hatchback","four wheeler");
        if(Set.of("bike","bikes","motorbike","motorbikes","motorcycle","motorcycles","scooter",
            "scooters","two-wheeler","two-wheelers").contains(token))
            return Set.of("bike","motorbike","motorcycle","scooter","two wheeler","two-wheeler");
        if(Set.of("taxi","cab","cabs").contains(token))return Set.of("taxi","cab");
        if(Set.of("van","vans").contains(token))return Set.of("van","minivan");
        if(Set.of("bus","buses").contains(token))return Set.of("bus","coach");
        return Set.of(token);
    }
    private boolean matchesText(Product p,String query){String hay=String.join(" ",safe(p.getName()),safe(p.getDescription()),safe(p.getCategoryName()),safe(p.getSubcategoryName())).toLowerCase(Locale.ROOT);return java.util.Arrays.stream(query.toLowerCase(Locale.ROOT).split("\\s+")).filter(t->t.length()>1).allMatch(hay::contains);}
    private int limit(){return Math.max(1,Math.min(properties.getMaxResults(),30));}
    private static String safe(String v){return v==null?"":v;} private boolean contains(String v,String q){return v!=null&&v.toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT));}
}
