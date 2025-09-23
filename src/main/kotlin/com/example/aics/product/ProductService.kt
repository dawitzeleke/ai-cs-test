package com.example.aics.product

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import java.math.BigDecimal

@Service
class ProductService(
    private val productRepository: ProductRepository,
    private val objectMapper: ObjectMapper
) {

    // Run at startup (initialDelay=0) and then once a day
    @Scheduled(initialDelay = 0, fixedDelay = 86_400_000)
    fun fetchAndSaveProducts() {
        val restTemplate = RestTemplate()
        val url = "https://famme.no/products.json"
        try {
            // Clear all products before inserting new ones
            productRepository.deleteAll()
            val response = restTemplate.getForObject(url, ShopifyProductResponse::class.java)
            response?.products?.take(50)?.forEach { shopifyProduct ->
                val product = convertToProduct(shopifyProduct)
                productRepository.save(product)
            }
        } catch (e: Exception) {
            // Swallow for demo purposes; in real life use logging
        }
    }

    private fun convertToProduct(shopifyProduct: ShopifyProduct): Product {
        val firstVariant = shopifyProduct.variants.firstOrNull()
        val firstImage = shopifyProduct.images.firstOrNull()
        return Product(
            title = shopifyProduct.title,
            handle = shopifyProduct.handle,
            vendor = shopifyProduct.vendor,
            productType = shopifyProduct.product_type,
            price = firstVariant?.price?.toBigDecimalOrNull(),
            compareAtPrice = firstVariant?.compare_at_price?.toBigDecimalOrNull(),
            description = shopifyProduct.body_html,
            featuredImage = firstImage?.src,
            variants = objectMapper.writeValueAsString(shopifyProduct.variants)
        )
    }

    fun getAllProducts(): List<Product> = productRepository.findAll()
    fun searchProducts(title: String): List<Product> = productRepository.findByTitleContaining(title)
    fun getProductById(id: Long): Product? = productRepository.findById(id)

    fun createProduct(product: Product): Product = productRepository.save(product)

    fun updateProduct(id: Long, product: Product): Product? {
        return if (productRepository.findById(id) != null) {
            productRepository.save(product.copy(id = id))
        } else {
            null
        }
    }

    fun deleteProduct(id: Long): Boolean = productRepository.deleteById(id)
}
