package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MenuRepository(private val dao: MenuDao) {
    val menuItems: Flow<List<MenuItemEntity>> = dao.observeMenuItems()

    val cafeSettings: Flow<CafeSettingsEntity> = dao.observeCafeSettings().map {
        it ?: CafeSettingsEntity()
    }

    suspend fun ensureSeedData() {
        if (dao.getMenuCount() == 0) {
            dao.insertAll(defaultMenuItems)
            dao.upsertCafeSettings(CafeSettingsEntity())
        }
    }

    suspend fun saveMenuItem(item: MenuItemEntity) {
        if (item.id == 0L) {
            dao.insertMenuItem(item)
        } else {
            dao.updateMenuItem(item)
        }
    }

    suspend fun deleteMenuItem(id: Long) {
        dao.deleteMenuItemById(id)
    }

    suspend fun updateCafeSettings(settings: CafeSettingsEntity) {
        dao.upsertCafeSettings(settings.copy(id = 1))
    }

    companion object {
        val defaultMenuItems: List<MenuItemEntity> = listOf(
            MenuItemEntity(
                name = "Chicken Steam Momo",
                category = MenuCategory.MOMO.name,
                priceNpr = 260,
                description = "Hand-pleated Himalayan dumplings stuffed with juicy minced chicken, ginger, garlic, and fresh coriander. Served steaming hot with roasted sesame-tomato achar.",
                ingredients = "Minced Chicken, Fresh Ginger, Garlic, Scallions, Coriander, Roasted Sesame Achar",
                prepTimeMinutes = 15,
                spiceLevel = 2,
                isVeg = false,
                isFeatured = true,
                rating = 4.9f,
                badgeText = "Chef's #1",
                imageResKey = "momo",
                arEnabled = true
            ),
            MenuItemEntity(
                name = "Veg Jhol Momo",
                category = MenuCategory.MOMO.name,
                priceNpr = 240,
                description = "Delicate garden-vegetable dumplings bathed in a rich, tangy, spiced Kathmandu-style sesame and soybean broth topped with toasted cumin oil.",
                ingredients = "Cabbage, Paneer, Carrots, Mushroom, Sesame Broth, Timur Pepper, Cilantro",
                prepTimeMinutes = 14,
                spiceLevel = 2,
                isVeg = true,
                isFeatured = false,
                rating = 4.8f,
                badgeText = "Kathmandu Style",
                imageResKey = "momo",
                arEnabled = true
            ),
            MenuItemEntity(
                name = "Buff Chilli Momo",
                category = MenuCategory.MOMO.name,
                priceNpr = 310,
                description = "Crispy golden-fried buff momos wok-tossed with bell peppers, caramelized onions, green chillies, and our fiery Himalayan garlic glaze.",
                ingredients = "Crispy Buff Momo, Bell Peppers, Red Onion, Green Chilli, Garlic Soy Glaze",
                prepTimeMinutes = 18,
                spiceLevel = 3,
                isVeg = false,
                isFeatured = false,
                rating = 4.8f,
                badgeText = "Spicy Hit",
                imageResKey = "momo",
                arEnabled = true
            ),
            MenuItemEntity(
                name = "Classic Double Smash Burger",
                category = MenuCategory.BURGERS.name,
                priceNpr = 490,
                description = "Two seared prime patties with molten aged cheddar, caramelized onions, crisp lettuce, and smoky house sauce inside a toasted brioche bun with truffle fries.",
                ingredients = "Double Beef Patty, Aged Cheddar, Brioche Bun, Caramelized Onion, House Sauce, Truffle Fries",
                prepTimeMinutes = 16,
                spiceLevel = 1,
                isVeg = false,
                isFeatured = true,
                rating = 4.9f,
                badgeText = "Bestseller",
                imageResKey = "burger",
                arEnabled = true
            ),
            MenuItemEntity(
                name = "Crispy Paneer Tikka Burger",
                category = MenuCategory.BURGERS.name,
                priceNpr = 390,
                description = "Spiced golden-crusted cottage cheese patty layered with mint-coriander crema, pickled red onions, crisp iceberg, and charred tomato on brioche.",
                ingredients = "Tandoori Paneer, Mint Crema, Pickled Onion, Brioche Bun, Masala Fries",
                prepTimeMinutes = 15,
                spiceLevel = 2,
                isVeg = true,
                isFeatured = false,
                rating = 4.6f,
                badgeText = "Veg Favorite",
                imageResKey = "burger",
                arEnabled = true
            ),
            MenuItemEntity(
                name = "Wood-Fired Margherita",
                category = MenuCategory.PIZZA.name,
                priceNpr = 560,
                description = "48-hour fermented Neapolitan sourdough baked at 450°C with blistered crust, San Marzano tomato sauce, fresh buffalo mozzarella, basil, and olive oil.",
                ingredients = "Sourdough Base, San Marzano Sauce, Buffalo Mozzarella, Fresh Basil, Olive Oil",
                prepTimeMinutes = 14,
                spiceLevel = 0,
                isVeg = true,
                isFeatured = true,
                rating = 4.8f,
                badgeText = "Wood-Fired",
                imageResKey = "pizza",
                arEnabled = true
            ),
            MenuItemEntity(
                name = "Himalayan Smoked Chicken Pizza",
                category = MenuCategory.PIZZA.name,
                priceNpr = 680,
                description = "Charcoal-kissed sourdough pizza topped with smoked chicken tikka, melted mozzarella, roasted garlic, jalapeños, red onion, and herb oil.",
                ingredients = "Smoked Chicken, Mozzarella, Roasted Garlic, Jalapeño, Red Onion, Oregano",
                prepTimeMinutes = 16,
                spiceLevel = 2,
                isVeg = false,
                isFeatured = false,
                rating = 4.9f,
                badgeText = "House Special",
                imageResKey = "pizza",
                arEnabled = true
            ),
            MenuItemEntity(
                name = "Specialty Cappuccino",
                category = MenuCategory.DRINKS.name,
                priceNpr = 210,
                description = "Single-origin Nepali Ilam & Gulmi medium-dark roast double espresso crowned with velvety microfoam tulip latte art.",
                ingredients = "Double Espresso, Steamed Whole Milk, Silky Microfoam, Himalayan Cocoa Dust",
                prepTimeMinutes = 6,
                spiceLevel = 0,
                isVeg = true,
                isFeatured = true,
                rating = 4.9f,
                badgeText = "Signature Brew",
                imageResKey = "coffee",
                arEnabled = true
            ),
            MenuItemEntity(
                name = "Iced Himalayan Peach Tea",
                category = MenuCategory.DRINKS.name,
                priceNpr = 180,
                description = "Chilled Ilam black tea infused with ripe orchard peach puree, fresh mint leaves, lemon zest, and raw mountain honey over crystal ice.",
                ingredients = "Ilam Black Tea, Peach Puree, Fresh Mint, Lemon, Wild Honey",
                prepTimeMinutes = 5,
                spiceLevel = 0,
                isVeg = true,
                isFeatured = false,
                rating = 4.7f,
                badgeText = "Refreshing",
                imageResKey = "coffee",
                arEnabled = false
            ),
            MenuItemEntity(
                name = "Molten Dark Chocolate Cake",
                category = MenuCategory.DESSERTS.name,
                priceNpr = 320,
                description = "Warm Belgian dark chocolate cake with a luscious flowing ganache center, lightly dusted with gold cocoa and paired with vanilla bean cream.",
                ingredients = "70% Dark Chocolate, Butter, Free-Range Egg, Cocoa Dust, Vanilla Cream",
                prepTimeMinutes = 10,
                spiceLevel = 0,
                isVeg = true,
                isFeatured = false,
                rating = 4.9f,
                badgeText = "Warm Sweet",
                imageResKey = "dessert",
                arEnabled = true
            )
        )
    }
}
