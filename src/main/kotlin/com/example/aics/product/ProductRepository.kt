package com.example.aics.product

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.time.LocalDateTime

@Repository
class ProductRepository(private val jdbcClient: JdbcClient) {

    private fun mapRow(rs: java.sql.ResultSet): Product {
        val idObj = rs.getObject("id")
        val id = if (idObj != null) (idObj as Number).toLong() else null
        val createdTs: Timestamp? = rs.getTimestamp("created_at")
        val updatedTs: Timestamp? = rs.getTimestamp("updated_at")
        return Product(
            id = id,
            title = rs.getString("title") ?: "",
            handle = rs.getString("handle"),
            vendor = rs.getString("vendor"),
            productType = rs.getString("product_type"),
            price = rs.getBigDecimal("price"),
            compareAtPrice = rs.getBigDecimal("compare_at_price"),
            description = rs.getString("description"),
            featuredImage = rs.getString("featured_image"),
            variants = rs.getString("variants"),
            createdAt = createdTs?.toLocalDateTime() ?: LocalDateTime.now(),
            updatedAt = updatedTs?.toLocalDateTime() ?: LocalDateTime.now()
        )
    }

    fun findAll(): List<Product> =
        jdbcClient.sql("SELECT * FROM products ORDER BY created_at DESC")
            .query { rs, _ -> mapRow(rs) }
            .list()

    fun findById(id: Long): Product? =
        jdbcClient.sql("SELECT * FROM products WHERE id = :id")
            .param("id", id)
            .query { rs, _ -> mapRow(rs) }
            .list()
            .firstOrNull()

    fun findByTitleContaining(title: String): List<Product> =
        jdbcClient.sql("SELECT * FROM products WHERE title ILIKE :title ORDER BY title")
            .param("title", "%$title%")
            .query { rs, _ -> mapRow(rs) }
            .list()

    fun save(product: Product): Product {
        return if (product.id == null) {
            val now = Timestamp.valueOf(LocalDateTime.now())
            val newId = jdbcClient.sql(
                """
                INSERT INTO products 
                (title, handle, vendor, product_type, price, compare_at_price, description, featured_image, variants, created_at, updated_at) 
                VALUES (:title, :handle, :vendor, :product_type, :price, :compare_at_price, :description, :featured_image, CAST(:variants AS jsonb), :created_at, :updated_at)
                RETURNING id
                """.trimIndent()
            )
                .param("title", product.title)
                .param("handle", product.handle)
                .param("vendor", product.vendor)
                .param("product_type", product.productType)
                .param("price", product.price)
                .param("compare_at_price", product.compareAtPrice)
                .param("description", product.description)
                .param("featured_image", product.featuredImage)
                .param("variants", product.variants)
                .param("created_at", now)
                .param("updated_at", now)
                .query(Long::class.java)
                .single()
            product.copy(id = newId)
        } else {
            jdbcClient.sql(
                """
                UPDATE products SET 
                title = :title, handle = :handle, vendor = :vendor, product_type = :product_type, price = :price, compare_at_price = :compare_at_price, 
                description = :description, featured_image = :featured_image, variants = CAST(:variants AS jsonb), updated_at = :updated_at
                WHERE id = :id
                """.trimIndent()
            )
                .param("title", product.title)
                .param("handle", product.handle)
                .param("vendor", product.vendor)
                .param("product_type", product.productType)
                .param("price", product.price)
                .param("compare_at_price", product.compareAtPrice)
                .param("description", product.description)
                .param("featured_image", product.featuredImage)
                .param("variants", product.variants)
                .param("updated_at", Timestamp.valueOf(LocalDateTime.now()))
                .param("id", product.id)
                .update()
            product
        }
    }

    fun deleteById(id: Long): Boolean {
        val rows = jdbcClient.sql("DELETE FROM products WHERE id = :id")
            .param("id", id)
            .update()
        return rows > 0
    }
    fun deleteAll() {
        jdbcClient.sql("DELETE FROM products").update()
    }
}
