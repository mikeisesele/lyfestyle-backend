package com.michael.lyfestyle.repository

import com.michael.lyfestyle.entity.Category
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface CategoryRepository : JpaRepository<Category, Long> {

    fun findByName(name: String): Optional<Category>

    fun existsByName(name: String): Boolean
}
