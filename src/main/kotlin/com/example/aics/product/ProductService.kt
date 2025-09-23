package com.example.aics.product

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import java.math.BigDecimal

@Service
class ProductService(
    private val productRepository: ProductRepository,
    private val objectMapper: ObjectMapper
) {

    init {
        // This runs once after the bean is created (like @PostConstruct)
        fetchAndSaveProducts()
    }
    fun init() {
        if (repo.count() == 0L) {
            repo.saveAll(
                listOf(
                    Product(title = "Laptop", vendor = "Dell", price = 1200.toBigDecimal(), description = "Powerful laptop"),
                    Product(title = "Phone", vendor = "Samsung", price = 800.toBigDecimal(), description = "Smartphone"),
                    Product(title = "Headphones", vendor = "Sony", price = 150.toBigDecimal(), description = "Noise cancelling")
                )
            )
        }
    }

    fun getAll(): List<Product> = productRepository.findAll()
    fun fetchAndSaveProducts() {
        val restTemplate = RestTemplate()
        val url = "https://famme.no/products.json"

        try {
            val response = restTemplate.getForObject(url, ShopifyProductResponse::class.java)
            response?.products?.take(50)?.forEach { shopifyProduct ->
                val product = convertToProduct(shopifyProduct)
                val saved = productRepository.save(product)
                println("Saved product: ${saved.title} with ID: ${saved.id}")
            }
        } catch (e: Exception) {
            println("Failed to fetch products: ${e.message}")
        }
    }

    private fun convertToProduct(shopifyProduct: ShopifyProduct): Product {
        val firstVariant = shopifyProduct.variants.firstOrNull()
        val firstImage = shopifyProduct.images?.firstOrNull()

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
