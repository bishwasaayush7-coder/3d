package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val priceNpr: Int,
    val description: String,
    val ingredients: String,
    val prepTimeMinutes: Int,
    val spiceLevel: Int, // 0 = None, 1 = Mild, 2 = Medium, 3 = Hot
    val isVeg: Boolean,
    val isFeatured: Boolean,
    val rating: Float = 4.7f,
    val badgeText: String = "",
    val imageResKey: String = "momo", // momo, burger, pizza, coffee, dessert
    val imageUrl: String = "",
    val modelGlbUrl: String = "",
    val modelUsdzUrl: String = "",
    val arEnabled: Boolean = true
) {
    val categoryEnum: MenuCategory
        get() = MenuCategory.fromName(category)

    val ingredientList: List<String>
        get() = ingredients.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val hasRemote3DModel: Boolean
        get() = modelGlbUrl.isNotBlank() &&
            (modelGlbUrl.startsWith("http://") || modelGlbUrl.startsWith("https://"))
}
