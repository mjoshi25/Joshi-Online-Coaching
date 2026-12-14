package com.asmj.marketplace.ai;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@Validated
public class ShopAssistantController {
    private final MarketplaceShopSearchService search;
    public ShopAssistantController(MarketplaceShopSearchService search){this.search=search;}
    @GetMapping("/ai/shop-assistant") public String page(Model model){model.addAttribute("pageTitle","ASMJ Shoppe AI Shopping Assistant");return "ai/shop-assistant";}
    @PostMapping("/api/ai/shop-search") @ResponseBody public ResponseEntity<ShopSearchResponse> search(@Valid @RequestBody ShopSearchRequest request){return ResponseEntity.ok(search.search(request.message()));}
}
