package com.michael.lyfestyle.repository

import com.michael.lyfestyle.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface UserRepository : JpaRepository<User, Long> {
    fun findByEmail(email: String): Optional<User>

    fun existsByEmail(email: String): Boolean

    @Query("SELECT u FROM User u JOIN u.followers f WHERE f.id = :userId")
    fun findFollowing(userId: Long): List<User>

    @Query("SELECT u.followers FROM User u WHERE u.id = :userId")
    fun findFollowers(userId: Long): List<User>

    @Query("SELECT COUNT(f) FROM User u JOIN u.followers f WHERE u.id = :userId")
    fun countFollowers(userId: Long): Long

    @Query("SELECT COUNT(u) FROM User u JOIN u.followers f WHERE f.id = :userId")
    fun countFollowing(userId: Long): Long
}
