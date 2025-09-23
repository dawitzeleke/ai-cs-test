package com.example.aics.product

import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@Controller
@RequestMapping("/products")
class ProductController(private val productService: ProductService) {

    @GetMapping
    fun productsPage(model: Model): String {
        model.addAttribute("products", productService.getAllProducts())
        return "products"
    }
    @GetMapping
    fun getAll() = productService.getAll()

    @PostMapping
    fun addProduct(@RequestBody product: Product) = service.add(product)
    @GetMapping("/search")
    fun searchProducts(@RequestParam query: String, model: Model): String {
        val products = if (query.isBlank()) {
            productService.getAllProducts()
        } else {
            productService.searchProducts(query)
        }
        model.addAttribute("products", products)
        return "fragments/product-table :: productTable"
    }

    @PostMapping
    @ResponseBody
    fun createProduct(@RequestBody product: Product): ResponseEntity<Product> {
        return ResponseEntity.ok(productService.createProduct(product))
    }

    @GetMapping("/{id}")
    @ResponseBody
    fun getProduct(@PathVariable id: Long): ResponseEntity<Product> {
        return productService.getProductById(id)?.let {
            ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

    @PutMapping("/{id}")
    @ResponseBody
    fun updateProduct(@PathVariable id: Long, @RequestBody product: Product): ResponseEntity<Product> {
        return productService.updateProduct(id, product)?.let {
            ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    fun deleteProduct(@PathVariable id: Long): ResponseEntity<Void> {
        return if (productService.deleteProduct(id)) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
