package com.example.aics.product

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.Timestamp
import java.time.LocalDateTime

@Repository
class ProductRepository(private val jdbcTemplate: JdbcTemplate) {

    private val productRowMapper = RowMapper { rs: ResultSet, _: Int ->
        // Use getObject where possible for nullable columns
        val idObj = rs.getObject("id")
        val id = if (idObj != null) (idObj as Number).toLong() else null

        val createdTs: Timestamp? = rs.getTimestamp("created_at")
        val updatedTs: Timestamp? = rs.getTimestamp("updated_at")

        Product(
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
        jdbcTemplate.query("SELECT * FROM products ORDER BY created_at DESC", productRowMapper)

    fun findById(id: Long): Product? =
        jdbcTemplate.query("SELECT * FROM products WHERE id = ?", productRowMapper, id).firstOrNull()

    fun findByTitleContaining(title: String): List<Product> =
        jdbcTemplate.query(
            "SELECT * FROM products WHERE title ILIKE ? ORDER BY title",
            productRowMapper,
            "%$title%"
        )

    fun save(product: Product): Product {
        return if (product.id == null) {
            val keyHolder = GeneratedKeyHolder()
            jdbcTemplate.update({ connection ->
                val ps = connection.prepareStatement(
                    """
                    INSERT INTO products 
                    (title, handle, vendor, product_type, price, compare_at_price, description, featured_image, variants, created_at, updated_at) 
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """.trimIndent(),
                    arrayOf("id")
                )
                ps.setString(1, product.title)
                ps.setString(2, product.handle)
                ps.setString(3, product.vendor)
                ps.setString(4, product.productType)
                if (product.price != null) ps.setBigDecimal(5, product.price) else ps.setNull(5, java.sql.Types.NUMERIC)
                if (product.compareAtPrice != null) ps.setBigDecimal(6, product.compareAtPrice) else ps.setNull(6, java.sql.Types.NUMERIC)
                ps.setString(7, product.description)
                ps.setString(8, product.featuredImage)
                ps.setString(9, product.variants)
                val now = Timestamp.valueOf(LocalDateTime.now())
                ps.setTimestamp(10, now)
                ps.setTimestamp(11, now)
                ps
            }, keyHolder)

            val newId = keyHolder.key?.toLong()
            product.copy(id = newId)
        } else {
            jdbcTemplate.update(
                """
                UPDATE products SET 
                title = ?, handle = ?, vendor = ?, product_type = ?, price = ?, compare_at_price = ?, 
                description = ?, featured_image = ?, variants = ?, updated_at = ?
                WHERE id = ?
                """.trimIndent(),
                product.title,
                product.handle,
                product.vendor,
                product.productType,
                product.price,
                product.compareAtPrice,
                product.description,
                product.featuredImage,
                product.variants,
                Timestamp.valueOf(LocalDateTime.now()),
                product.id
            )
            product
        }
    }

    fun deleteById(id: Long): Boolean {
        val rowsAffected = jdbcTemplate.update("DELETE FROM products WHERE id = ?", id)
        return rowsAffected > 0
    }
}
