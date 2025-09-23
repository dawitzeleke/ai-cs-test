package com.example.aics.product

import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@Controller
@RequestMapping("/products")
class ProductController(private val productService: ProductService) {
    @PostMapping("/load")
    fun loadProducts(model: Model): String {
        productService.fetchAndSaveProducts()
        model.addAttribute("products", productService.getAllProducts())
        return "fragments/product-table :: productTable"
    }

    @GetMapping
    fun productsPage(model: Model): String {
        model.addAttribute("products", productService.getAllProducts())
        return "products"
    }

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

    @PostMapping(consumes = [MediaType.APPLICATION_FORM_URLENCODED_VALUE])
    fun createProductHx(product: Product, model: Model): String {
        productService.createProduct(product)
        model.addAttribute("products", productService.getAllProducts())
        return "fragments/product-table :: productTable"
    }

    @PostMapping(consumes = [MediaType.APPLICATION_JSON_VALUE])
    @ResponseBody
    fun createProductApi(@RequestBody product: Product): ResponseEntity<Product> {
        return ResponseEntity.ok(productService.createProduct(product))
    }

    @GetMapping("/{id}")
    @ResponseBody
    fun getProduct(@PathVariable id: Long): ResponseEntity<Product> {
        return productService.getProductById(id)?.let {
            ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

    @GetMapping("/{id}/edit")
    fun editProductPage(@PathVariable id: Long, model: Model): String {
        val product = productService.getProductById(id)
            ?: return "redirect:/products"
        model.addAttribute("product", product)
        return "product-edit"
    }

    @PostMapping("/{id}", consumes = [MediaType.APPLICATION_FORM_URLENCODED_VALUE])
    fun updateProductHx(@PathVariable id: Long, product: Product): String {
        productService.updateProduct(id, product)
        return "redirect:/products"
    }

    @PutMapping("/{id}", consumes = [MediaType.APPLICATION_FORM_URLENCODED_VALUE])
    fun updateProductPutForm(@PathVariable id: Long, product: Product): String {
        productService.updateProduct(id, product)
        return "redirect:/products"
    }

    @PutMapping("/{id}")
    @ResponseBody
    fun updateProductApi(@PathVariable id: Long, @RequestBody product: Product): ResponseEntity<Product> {
        return productService.updateProduct(id, product)?.let {
            ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

    @DeleteMapping("/{id}")
    fun deleteProductHx(@PathVariable id: Long, model: Model): String {
        productService.deleteProduct(id)
        model.addAttribute("products", productService.getAllProducts())
        return "fragments/product-table :: productTable"
    }
}
