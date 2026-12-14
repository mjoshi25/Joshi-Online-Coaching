package com.asmj.marketplace.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShopSearchRequest(@NotBlank @Size(max=500) String message) {}
