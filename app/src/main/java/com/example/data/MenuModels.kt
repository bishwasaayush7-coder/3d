package com.example.data

enum class MenuCategory(val label: String) {
    ALL("All"),
    MOMO("Momo"),
    BURGERS("Burgers"),
    PIZZA("Pizza"),
    DRINKS("Drinks"),
    DESSERTS("Desserts");

    companion object {
        fun fromName(value: String): MenuCategory =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: MOMO

        val dishCategories: List<MenuCategory>
            get() = entries.filter { it != ALL }
    }
}

enum class DietaryFilter(val label: String) {
    ALL("All"),
    VEG("Veg"),
    NON_VEG("Non-Veg")
}

enum class OrderType(val label: String) {
    DINE_IN("Dine-in"),
    TAKEAWAY("Takeaway")
}

enum class PaymentMethod(val label: String) {
    KHALTI("Khalti"),
    ESEWA("eSewa")
}

data class CartEntry(
    val item: MenuItemEntity,
    val quantity: Int
)
