package com.michael.lyfestyle.config

import com.michael.lyfestyle.entity.Category
import com.michael.lyfestyle.repository.CategoryRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class DataInitializer {

    @Bean
    fun initCategories(categoryRepository: CategoryRepository) = CommandLineRunner {
        val defaultCategories = listOf(
            Category(name = "Music", description = "Concerts, festivals, and live performances"),
            Category(name = "Sports", description = "Sports events, games, and athletic competitions"),
            Category(name = "Arts & Culture", description = "Art exhibitions, museums, and cultural events"),
            Category(name = "Food & Drink", description = "Food festivals, wine tastings, and culinary events"),
            Category(name = "Business", description = "Networking events, conferences, and workshops"),
            Category(name = "Technology", description = "Tech meetups, hackathons, and conferences"),
            Category(name = "Health & Wellness", description = "Fitness classes, yoga, and wellness retreats"),
            Category(name = "Education", description = "Workshops, seminars, and educational events"),
            Category(name = "Community", description = "Community gatherings and local events"),
            Category(name = "Entertainment", description = "Shows, performances, and entertainment events"),
            Category(name = "Fashion", description = "Fashion shows and style events"),
            Category(name = "Charity", description = "Fundraisers and charitable events"),
            Category(name = "Outdoor", description = "Outdoor adventures and nature events"),
            Category(name = "Nightlife", description = "Club events, parties, and nightlife"),
            Category(name = "Family", description = "Family-friendly events and activities")
        )

        defaultCategories.forEach { category ->
            if (!categoryRepository.existsByName(category.name)) {
                categoryRepository.save(category)
            }
        }
    }
}
