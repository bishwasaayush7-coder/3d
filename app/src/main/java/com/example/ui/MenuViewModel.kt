package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CafeSettingsEntity
import com.example.data.CartEntry
import com.example.data.DietaryFilter
import com.example.data.MenuCategory
import com.example.data.MenuItemEntity
import com.example.data.MenuRepository
import com.example.data.OrderType
import com.example.data.PaymentMethod
import com.example.util.formatNpr
import com.example.util.sanitizeTableNumber
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class MenuUiState(
    val settings: CafeSettingsEntity = CafeSettingsEntity(),
    val allItems: List<MenuItemEntity> = emptyList(),
    val filteredItems: List<MenuItemEntity> = emptyList(),
    val featuredItems: List<MenuItemEntity> = emptyList(),
    val selectedCategory: MenuCategory = MenuCategory.ALL,
    val dietaryFilter: DietaryFilter = DietaryFilter.ALL,
    val searchQuery: String = "",
    val cartMap: Map<Long, Int> = emptyMap(),
    val orderType: OrderType = OrderType.DINE_IN,
    val specialNotes: String = "",
    val includeVat: Boolean = true,
    val selectedDish: MenuItemEntity? = null,
    val arCameraDish: MenuItemEntity? = null,
    val showCartDrawer: Boolean = false,
    val showOrderSummary: Boolean = false,
    val showOwnerPanel: Boolean = false,
    val ownerInitialTab: Int = 0,
    val editingDish: MenuItemEntity? = null,
    val activePaymentModal: PaymentMethod? = null,
    val lastOrderCode: String = "",
    val paymentConfirmed: Boolean = false,
    val statusMessage: String? = null
) {
    val cartEntries: List<CartEntry>
        get() = cartMap.mapNotNull { (id, qty) ->
            val dish = allItems.firstOrNull { it.id == id }
            if (dish != null && qty > 0) CartEntry(dish, qty) else null
        }

    val totalItemCount: Int
        get() = cartEntries.sumOf { it.quantity }

    val subtotalNpr: Int
        get() = cartEntries.sumOf { it.item.priceNpr * it.quantity }

    val vatNpr: Int
        get() = if (includeVat) (subtotalNpr * 0.13).roundToInt() else 0

    val grandTotalNpr: Int
        get() = subtotalNpr + vatNpr

    fun buildOrderBillText(): String {
        val table = sanitizeTableNumber(settings.tableNumber)
        val header = buildString {
            appendLine("*${settings.cafeName}*")
            appendLine("Order: #${lastOrderCode.ifBlank { "HC-NEW" }}")
            appendLine("Type: ${orderType.label}${if (orderType == OrderType.DINE_IN) " • Table $table" else ""}")
            appendLine("-----------------------")
            cartEntries.forEach { entry ->
                appendLine("${entry.quantity}x ${entry.item.name} — ${formatNpr(entry.item.priceNpr * entry.quantity)}")
            }
            appendLine("-----------------------")
            appendLine("Subtotal: ${formatNpr(subtotalNpr)}")
            if (includeVat) {
                appendLine("VAT (13%): ${formatNpr(vatNpr)}")
            }
            appendLine("*Total: ${formatNpr(grandTotalNpr)}*")
            if (specialNotes.isNotBlank()) {
                appendLine("Notes: ${specialNotes.trim()}")
            }
        }
        return header.trim()
    }
}

private data class LocalUiSlice(
    val selectedCategory: MenuCategory = MenuCategory.ALL,
    val dietaryFilter: DietaryFilter = DietaryFilter.ALL,
    val searchQuery: String = "",
    val cartMap: Map<Long, Int> = emptyMap(),
    val orderType: OrderType = OrderType.DINE_IN,
    val specialNotes: String = "",
    val includeVat: Boolean = true,
    val selectedDishId: Long? = null,
    val arCameraDishId: Long? = null,
    val showCartDrawer: Boolean = false,
    val showOrderSummary: Boolean = false,
    val showOwnerPanel: Boolean = false,
    val ownerInitialTab: Int = 0,
    val editingDish: MenuItemEntity? = null,
    val activePaymentModal: PaymentMethod? = null,
    val lastOrderCode: String = "",
    val paymentConfirmed: Boolean = false,
    val statusMessage: String? = null
)

class MenuViewModel(private val repository: MenuRepository) : ViewModel() {

    private val localState = MutableStateFlow(LocalUiSlice())

    val uiState: StateFlow<MenuUiState> = combine(
        repository.cafeSettings,
        repository.menuItems,
        localState
    ) { settings, items, local ->
        val query = local.searchQuery.trim().lowercase()
        val filtered = items.filter { dish ->
            val catMatch = local.selectedCategory == MenuCategory.ALL ||
                dish.categoryEnum == local.selectedCategory
            val dietMatch = when (local.dietaryFilter) {
                DietaryFilter.ALL -> true
                DietaryFilter.VEG -> dish.isVeg
                DietaryFilter.NON_VEG -> !dish.isVeg
            }
            val searchMatch = query.isEmpty() ||
                dish.name.lowercase().contains(query) ||
                dish.description.lowercase().contains(query) ||
                dish.ingredients.lowercase().contains(query) ||
                dish.category.lowercase().contains(query)
            catMatch && dietMatch && searchMatch
        }
        val featured = items.filter { it.isFeatured }.ifEmpty { items.take(4) }
        val selectedDish = local.selectedDishId?.let { id -> items.firstOrNull { it.id == id } }
        val arCameraDish = local.arCameraDishId?.let { id -> items.firstOrNull { it.id == id } }

        MenuUiState(
            settings = settings,
            allItems = items,
            filteredItems = filtered,
            featuredItems = featured,
            selectedCategory = local.selectedCategory,
            dietaryFilter = local.dietaryFilter,
            searchQuery = local.searchQuery,
            cartMap = local.cartMap,
            orderType = local.orderType,
            specialNotes = local.specialNotes,
            includeVat = local.includeVat,
            selectedDish = selectedDish,
            arCameraDish = arCameraDish,
            showCartDrawer = local.showCartDrawer,
            showOrderSummary = local.showOrderSummary,
            showOwnerPanel = local.showOwnerPanel,
            ownerInitialTab = local.ownerInitialTab,
            editingDish = local.editingDish,
            activePaymentModal = local.activePaymentModal,
            lastOrderCode = local.lastOrderCode,
            paymentConfirmed = local.paymentConfirmed,
            statusMessage = local.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MenuUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
    }

    fun selectCategory(category: MenuCategory) {
        localState.update { it.copy(selectedCategory = category) }
    }

    fun selectDietaryFilter(filter: DietaryFilter) {
        localState.update { it.copy(dietaryFilter = filter) }
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun openDishDetail(dish: MenuItemEntity) {
        localState.update { it.copy(selectedDishId = dish.id) }
    }

    fun closeDishDetail() {
        localState.update { it.copy(selectedDishId = null) }
    }

    fun openArCamera(dish: MenuItemEntity? = null) {
        val targetId = dish?.id
            ?: uiState.value.featuredItems.firstOrNull()?.id
            ?: uiState.value.allItems.firstOrNull()?.id
        localState.update {
            it.copy(
                selectedDishId = null,
                arCameraDishId = targetId
            )
        }
    }

    fun selectArCameraDish(dish: MenuItemEntity) {
        localState.update { it.copy(arCameraDishId = dish.id) }
    }

    fun closeArCamera() {
        localState.update { it.copy(arCameraDishId = null) }
    }

    fun addToCart(dishId: Long, qtyToAdd: Int = 1) {
        localState.update { state ->
            val current = state.cartMap[dishId] ?: 0
            val next = (current + qtyToAdd).coerceAtMost(99)
            state.copy(
                cartMap = state.cartMap + (dishId to next),
                statusMessage = "Added to order"
            )
        }
    }

    fun decrementCartItem(dishId: Long) {
        localState.update { state ->
            val current = state.cartMap[dishId] ?: 0
            val updated = if (current <= 1) {
                state.cartMap - dishId
            } else {
                state.cartMap + (dishId to (current - 1))
            }
            state.copy(cartMap = updated)
        }
    }

    fun clearCart() {
        localState.update {
            it.copy(
                cartMap = emptyMap(),
                specialNotes = "",
                showCartDrawer = false,
                showOrderSummary = false,
                paymentConfirmed = false,
                activePaymentModal = null
            )
        }
    }

    fun setOrderType(type: OrderType) {
        localState.update { it.copy(orderType = type) }
    }

    fun setSpecialNotes(notes: String) {
        localState.update { it.copy(specialNotes = notes) }
    }

    fun toggleVat() {
        localState.update { it.copy(includeVat = !it.includeVat) }
    }

    fun openCartDrawer() {
        localState.update { it.copy(showCartDrawer = true, showOrderSummary = false) }
    }

    fun closeCartDrawer() {
        localState.update { it.copy(showCartDrawer = false) }
    }

    fun confirmOrder() {
        val code = "HC-${(1000..9999).random()}"
        localState.update {
            it.copy(
                showCartDrawer = false,
                showOrderSummary = true,
                lastOrderCode = code,
                paymentConfirmed = false
            )
        }
    }

    fun closeOrderSummary() {
        localState.update {
            it.copy(showOrderSummary = false, activePaymentModal = null)
        }
    }

    fun backToCartFromSummary() {
        localState.update {
            it.copy(showOrderSummary = false, showCartDrawer = true)
        }
    }

    fun openPaymentModal(method: PaymentMethod) {
        localState.update { it.copy(activePaymentModal = method, paymentConfirmed = false) }
    }

    fun confirmPaymentMockup() {
        localState.update {
            it.copy(
                paymentConfirmed = true,
                statusMessage = "Payment confirmed (Demo)"
            )
        }
    }

    fun closePaymentModal() {
        localState.update { it.copy(activePaymentModal = null) }
    }

    fun openOwnerPanel(initialTab: Int = 0, dishToEdit: MenuItemEntity? = null) {
        localState.update {
            it.copy(
                selectedDishId = null,
                showOwnerPanel = true,
                ownerInitialTab = initialTab,
                editingDish = dishToEdit
            )
        }
    }

    fun closeOwnerPanel() {
        localState.update { it.copy(showOwnerPanel = false, editingDish = null) }
    }

    fun setEditingDish(dish: MenuItemEntity?) {
        localState.update { it.copy(editingDish = dish) }
    }

    fun saveMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.saveMenuItem(item)
            localState.update {
                it.copy(
                    editingDish = null,
                    statusMessage = if (item.id == 0L) "Added ${item.name}" else "Updated ${item.name}"
                )
            }
        }
    }

    fun deleteMenuItem(id: Long) {
        viewModelScope.launch {
            repository.deleteMenuItem(id)
            localState.update { state ->
                state.copy(
                    cartMap = state.cartMap - id,
                    statusMessage = "Dish removed from menu"
                )
            }
        }
    }

    fun updateCafeSettings(
        cafeName: String,
        tagline: String,
        tableNumber: String,
        whatsappNumber: String,
        baseMenuUrl: String
    ) {
        viewModelScope.launch {
            repository.updateCafeSettings(
                CafeSettingsEntity(
                    id = 1,
                    cafeName = cafeName.trim().ifEmpty { "Hamro Cafe & Kitchen" },
                    tagline = tagline.trim().ifEmpty { "3D & AR Dining Experience" },
                    tableNumber = sanitizeTableNumber(tableNumber),
                    whatsappNumber = whatsappNumber.trim().filter { it.isDigit() }.ifEmpty { "9779800000000" },
                    baseMenuUrl = baseMenuUrl.trim().ifEmpty { "hamrocafe://menu" }
                )
            )
            localState.update { it.copy(statusMessage = "Cafe settings saved") }
        }
    }

    fun applyTableNumber(rawTable: String) {
        val current = uiState.value.settings
        val sanitized = sanitizeTableNumber(rawTable)
        viewModelScope.launch {
            repository.updateCafeSettings(current.copy(tableNumber = sanitized))
            localState.update { it.copy(statusMessage = "Switched to Table $sanitized") }
        }
    }

    fun clearStatusMessage() {
        localState.update { it.copy(statusMessage = null) }
    }

    class Factory(private val repository: MenuRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MenuViewModel(repository) as T
        }
    }
}
