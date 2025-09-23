package com.example.aics.product

import java.math.BigDecimal
import java.time.LocalDateTime

data class Product(
    val id: Long? = null,
    val title: String,
    val handle: String? = null,
    val vendor: String? = null,
    val productType: String? = null,
    val price: BigDecimal? = null,
    val compareAtPrice: BigDecimal? = null,
    val description: String? = null,
    val featuredImage: String? = null,
    val variants: String? = null, // JSONB as string (store JSONB in DB)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

data class ShopifyProductResponse(
    val products: List<ShopifyProduct> = emptyList()
)

data class ShopifyProduct(
    val id: Long,
    val title: String,
    val handle: String,
    val vendor: String,
    val product_type: String,
    val variants: List<ShopifyVariant> = emptyList(),
    val images: List<ShopifyImage> = emptyList(),
    val body_html: String? = null
)

data class ShopifyVariant(
    val price: String,
    val compare_at_price: String? = null,
    val title: String
)

data class ShopifyImage(
    val src: String
)
