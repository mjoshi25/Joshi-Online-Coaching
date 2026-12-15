package com.asmj.marketplace.config;

import com.asmj.marketplace.model.*;
import com.asmj.marketplace.product.*;
import com.asmj.marketplace.repository.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Opt-in, idempotent demonstration stores and realistic sample catalogue. */
@Component
@Order(5)
public class SureshMarketplaceSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(SureshMarketplaceSeeder.class);
    private static final String BATCH = "ASMJ_SURESH_STORES_V1";
    private final UserAccountRepository users;
    private final VendorProfileRepository profiles;
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final PasswordEncoder encoder;
    @Value("${app.seed.suresh-stores.create:false}") private boolean enabled;
    @Value("${app.seed.suresh-stores.password:}") private String password;

    public SureshMarketplaceSeeder(UserAccountRepository users, VendorProfileRepository profiles,
            CategoryRepository categories, ProductRepository products, PasswordEncoder encoder) {
        this.users=users; this.profiles=profiles; this.categories=categories; this.products=products; this.encoder=encoder;
    }
    @Override public void run(String... args) {
        if (!enabled) return;
        if (password == null || password.isBlank()) {
            log.warn("Suresh demo stores skipped: set APP_SEED_SURESH_STORES_PASSWORD before enabling.");
            return;
        }
        List<Category> active = new ArrayList<>(categories.findByActiveTrueOrderByNameAsc());
        ensureSubcategory(active, "Grocery & Food", "Fresh Vegetables");
        ensureSubcategory(active, "Grocery & Food", "Leafy Greens");
        ensureSubcategory(active, "Grocery & Food", "Fresh Fruits");
        ensureSubcategory(active, "Beauty & Personal Care", "Personal Care");
        ensureSubcategory(active, "Home & Kitchen", "Household Cleaning");
        for (Category c : active) categories.save(c);
        Store clothes = createStore("suresh.clothes@asmj.co.in","Suresh Clothes",
                "Clothing store for everyday family fashion, ethnic wear and accessories.", active);
        Store vegetables = createStore("suresh.vegetables@asmj.co.in","Suresh Vegetables",
                "Fresh vegetables and seasonal produce for everyday cooking.", active);
        Store general = createStore("suresh.allinone@asmj.co.in","Suresh All-in-One General Store",
                "Neighbourhood general store for groceries, household needs, stationery and personal care.", active);
        if (clothes != null) seed(clothes, active, List.of(
          p("men-shirt","Men's Casual Cotton Shirt","Men's Clothing","Comfortable regular-fit cotton casual shirt for everyday wear.","599",24,"https://images.unsplash.com/photo-1521572163474-6864f9cf17ab"),
          p("women-kurti","Women's Printed Cotton Kurti","Women's Clothing","Lightweight printed cotton kurti suitable for daily wear.","749",18,"https://images.unsplash.com/photo-1515886657613-9f3515b0c78f"),
          p("kids-set","Kids T-shirt and Shorts Set","Kids' Clothing","Soft everyday two-piece cotton clothing set for children.","499",20,"https://images.unsplash.com/photo-1519238263530"),
          p("saree","Women's Festive Printed Saree","Women's Clothing","Elegant printed saree for festive and family occasions.","1299",12,"https://images.unsplash.com/photo-1610030469983"),
          p("jeans","Men's Slim Fit Denim Jeans","Men's Clothing","Everyday denim jeans with a comfortable slim fit.","999",16,"https://images.unsplash.com/photo-1542272604"),
          p("sandals","Women's Everyday Sandals","Footwear","Comfortable lightweight sandals for daily use.","449",22,"https://images.unsplash.com/photo-1543163521")
        ));
        if (vegetables != null) seed(vegetables, active, List.of(
          p("tomato","Fresh Farm Tomatoes 1 kg","Fresh Vegetables","Fresh red tomatoes selected for curries, salads and daily cooking.","38",80,"https://images.unsplash.com/photo-1546094096-0df4bcaaa337"),
          p("potato","Fresh Potatoes 1 kg","Fresh Vegetables","Everyday table potatoes, sorted and packed by weight.","32",100,"https://images.unsplash.com/photo-1518977676601"),
          p("onion","Red Onions 1 kg","Fresh Vegetables","Fresh red onions for everyday Indian cooking.","42",90,"https://images.unsplash.com/photo-1508706000025-cd1f3a0c9c1a"),
          p("carrot","Fresh Carrots 500 g","Fresh Vegetables","Crunchy fresh carrots, cleaned and packed.","30",45,"https://images.unsplash.com/photo-1445282768818-728615cc910a"),
          p("spinach","Fresh Spinach Bunch","Leafy Greens","Fresh leafy spinach bunch for saag, dal and home cooking.","25",35,"https://images.unsplash.com/photo-1576045057995-568f588f82fb"),
          p("banana","Ripe Bananas 6 pcs","Fresh Fruits","Naturally ripened bananas for snacks and breakfast.","45",40,"https://images.unsplash.com/photo-1571771894821")
        ));
        if (general != null) seed(general, active, List.of(
          p("rice","Sona Masoori Rice 5 kg","Staples","Everyday medium-grain rice for regular home cooking.","425",30,"https://images.unsplash.com/photo-1586201375761"),
          p("atta","Whole Wheat Atta 5 kg","Staples","Whole wheat flour suitable for soft rotis and everyday meals.","245",28,"https://images.unsplash.com/photo-1627485937980"),
          p("oil","Sunflower Oil 1 L","Staples","Refined sunflower cooking oil in a one-litre pack.","155",32,"https://images.unsplash.com/photo-1474979266404"),
          p("tea","Assam CTC Tea 250 g","Beverages","Strong everyday CTC tea blend for a refreshing cup.","115",25,"https://images.unsplash.com/photo-1544787219"),
          p("soap","Bath Soap Value Pack","Personal Care","Everyday bathing soap value pack for family use.","120",26,"https://images.unsplash.com/photo-1600857544200-b2f666a9a2ec"),
          p("notebook","A4 Ruled Notebook","School Supplies","Ruled notebook for school, tuition and everyday notes.","55",60,"https://images.unsplash.com/photo-1531346878377"),
          p("detergent","Detergent Powder 1 kg","Household Cleaning","Laundry detergent powder for regular household washing.","110",24,"https://images.unsplash.com/photo-1585421514284"),
          p("biscuits","Glucose Biscuits Family Pack","Snacks","Crisp glucose biscuits in a family-size pack.","35",45,"https://images.unsplash.com/photo-1558961363")
        ));
        log.info("Suresh demo store seeding completed. Accounts are PENDING and products await admin approval.");
    }
    private Store createStore(String email,String name,String description,List<Category> cats) {
        UserAccount u=users.findByEmailIgnoreCase(email).orElse(null);
        if (u==null) {
            u=new UserAccount(); u.setEmail(email); u.setFullName(name); u.setPassword(encoder.encode(password));
            u.setRole(Role.ROLE_VENDOR); u.setVendorStatus(VendorStatus.PENDING); u.setEnabled(true);
            u.setTermsAccepted(true); u.setAcceptedTermsVersion("DEMO-SEED"); u.setTermsAcceptedAt(Instant.now());
            u=users.save(u);
        } else if (u.getRole()!=Role.ROLE_VENDOR) {
            log.error("Skipping {}: existing account is not a vendor.",email); return null;
        } else if (u.getVendorStatus()!=VendorStatus.APPROVED && u.getVendorStatus()!=VendorStatus.PENDING) {
            log.error("Skipping {}: existing vendor has status {}.",email,u.getVendorStatus()); return null;
        }
        VendorProfile vp=profiles.findByUserId(u.getId()).orElse(null);
        if(vp==null){vp=new VendorProfile();vp.setUserId(u.getId());vp.setBusinessName(name);vp.setBusinessDescription(description);
            vp.setAddressLine("Demo shop address - update before accepting live orders");vp.setCity("Bhawanipatna");vp.setState("Odisha");
            vp.setPinCode("766001");vp.setServiceablePinCodes(List.of("766001"));vp.setHomeDelivery(true);vp.setPickupFromShop(true);profiles.save(vp);}
        return new Store(u.getId(),name);
    }
    private void seed(Store store,List<Category> cats,List<Sample> samples) {
        int added=0;
        for(Sample s:samples){
            String key=BATCH+":"+store.userId()+":"+s.key();
            if(products.existsBySeedKey(key))continue;
            Category cat=findCategory(cats,s.category(),s.subcategory());
            if(cat==null){log.warn("Skipping product {}: active category/subcategory {}/{} not configured.",s.name(),s.category(),s.subcategory());continue;}
            Product p=new Product();p.setVendorUserId(store.userId());p.setVendorName(store.name());p.setName(s.name());p.setDescription(s.description());
            p.setCategoryId(cat.getId());p.setCategoryName(cat.getName());p.setSubcategoryName(s.subcategory());
            p.setHomeDelivery(true);p.setPickupFromShop(true);p.setPrice(new BigDecimal(s.price()));p.setStockQuantity(s.stock());
            p.setStatus(ProductStatus.PENDING);p.setImageUrl(s.image());p.setSeededTestProduct(true);p.setSeedBatchId(BATCH);p.setSeedKey(key);p.setCreatedAt(Instant.now());
            products.save(p);added++;
        }
        log.info("Seeded {} new pending products for {}",added,store.name());
    }
    private void ensureSubcategory(List<Category> cats, String categoryName, String subcategory) {
        cats.stream().filter(c -> c.getName().equalsIgnoreCase(categoryName)).findFirst().ifPresent(c -> {
            if (!c.getSubcategories().stream().anyMatch(x -> x.equalsIgnoreCase(subcategory))) c.getSubcategories().add(subcategory);
        });
    }
    private Category findCategory(List<Category> cats,String category,String sub) {
        return cats.stream().filter(c->c.getName().equalsIgnoreCase(category)&&c.getActiveSubcategories().stream().anyMatch(x->x.equalsIgnoreCase(sub))).findFirst().orElse(null);
    }
    private static Sample p(String key,String name,String sub,String desc,String price,int stock,String image) {
        // Resolve a valid Unsplash image URL; invalid placeholders are avoided.
        return new Sample(key,name,categoryFor(sub),sub,desc,price,stock,image);
    }
    private static String categoryFor(String sub) {
        return switch(sub){case "Men's Clothing","Women's Clothing","Kids' Clothing","Footwear" -> "Fashion & Clothing";
            case "Fresh Vegetables","Leafy Greens","Fresh Fruits" -> "Grocery & Food";
            case "Staples","Beverages","Snacks" -> "Grocery & Food";
            case "Personal Care" -> "Beauty & Personal Care";
            case "School Supplies" -> "Books & Stationery";
            case "Household Cleaning" -> "Home & Kitchen"; default -> "Grocery & Food";};
    }
    private record Store(String userId,String name){}
    private record Sample(String key,String name,String category,String subcategory,String description,String price,int stock,String image){}
}
