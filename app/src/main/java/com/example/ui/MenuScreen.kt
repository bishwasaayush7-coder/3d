package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DietaryFilter
import com.example.data.MenuCategory
import com.example.data.MenuItemEntity
import com.example.ui.components.ArBadge
import com.example.ui.components.ArTableCameraScreen
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.CartOrderDrawer
import com.example.ui.components.DietaryIndicator
import com.example.ui.components.DishDetailModal
import com.example.ui.components.DishImage
import com.example.ui.components.Featured3DShowcase
import com.example.ui.components.GlassContainer
import com.example.ui.components.OrderSummarySheet
import com.example.ui.components.OwnerAdminSheet
import com.example.ui.components.PaymentMockupDialog
import com.example.ui.components.Tilt3DCard
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CreamText
import com.example.ui.theme.EspressoElevated
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.NonVegRedBg
import com.example.ui.theme.StoneDim
import com.example.ui.theme.StoneMuted
import com.example.ui.theme.VegGreen
import com.example.ui.theme.VegGreenBg
import com.example.util.formatNpr
import com.example.util.sanitizeTableNumber

@Composable
fun MenuScreen(viewModel: MenuViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showQuickTableDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AtmosphericBackdrop()

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val columnCount = if (maxWidth >= 680.dp) 3 else 2
            val chunkedItems = remember(uiState.filteredItems, columnCount) {
                uiState.filteredItems.chunked(columnCount)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars),
                contentPadding = PaddingValues(bottom = 128.dp)
            ) {
                // Branded Glass Header
                item(key = "header") {
                    CafeHeaderBar(
                        cafeName = uiState.settings.cafeName,
                        tagline = uiState.settings.tagline,
                        tableNumber = uiState.settings.tableNumber,
                        onTableClick = { showQuickTableDialog = true },
                        onOwnerClick = { viewModel.openOwnerPanel(initialTab = 0) },
                        onOpenArCamera = { viewModel.openArCamera() }
                    )
                }

                // Hero 3D Showcase Carousel
                if (uiState.searchQuery.isBlank() &&
                    uiState.selectedCategory == MenuCategory.ALL &&
                    uiState.dietaryFilter == DietaryFilter.ALL
                ) {
                    item(key = "showcase") {
                        Spacer(Modifier.height(6.dp))
                        Featured3DShowcase(
                            items = uiState.featuredItems,
                            onDishClick = { viewModel.openDishDetail(it) },
                            onQuickAdd = { viewModel.addToCart(it.id, 1) }
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                }

                // Search Bar + Veg/Non-Veg Toggle
                item(key = "search_and_diet") {
                    SearchAndFilterSection(
                        query = uiState.searchQuery,
                        dietaryFilter = uiState.dietaryFilter,
                        onQueryChange = viewModel::updateSearchQuery,
                        onDietaryChange = viewModel::selectDietaryFilter
                    )
                }

                // Scrollable Category Tabs
                item(key = "categories") {
                    Spacer(Modifier.height(10.dp))
                    CategoryTabsRow(
                        selected = uiState.selectedCategory,
                        onSelect = viewModel::selectCategory
                    )
                    Spacer(Modifier.height(12.dp))
                }

                // Menu section label
                item(key = "menu_heading") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.selectedCategory == MenuCategory.ALL) "Explore Menu"
                            else uiState.selectedCategory.label,
                            style = MaterialTheme.typography.headlineMedium,
                            color = CreamText
                        )
                        Text(
                            text = "${uiState.filteredItems.size} dishes",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneMuted
                        )
                    }
                }

                // Empty State
                if (chunkedItems.isEmpty()) {
                    item(key = "empty") {
                        GlassContainer(
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 20.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = GoldBright.copy(alpha = 0.7f),
                                    modifier = Modifier.size(38.dp)
                                )
                                Text(
                                    text = "No matching dishes",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CreamText
                                )
                                Text(
                                    text = "Try clearing your search or switching dietary filters.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StoneMuted
                                )
                                TextButton(onClick = {
                                    viewModel.updateSearchQuery("")
                                    viewModel.selectCategory(MenuCategory.ALL)
                                    viewModel.selectDietaryFilter(DietaryFilter.ALL)
                                }) {
                                    Text("Reset Filters", color = GoldBright)
                                }
                            }
                        }
                    }
                } else {
                    // Responsive 3D-tilt Grid Rows
                    items(chunkedItems, key = { row -> row.joinToString("_") { "${it.id}" } }) { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { dish ->
                                MenuDishCard(
                                    dish = dish,
                                    quantityInCart = uiState.cartMap[dish.id] ?: 0,
                                    onCardClick = { viewModel.openDishDetail(dish) },
                                    onIncrement = { viewModel.addToCart(dish.id, 1) },
                                    onDecrement = { viewModel.decrementCartItem(dish.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columnCount - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Snackbar Host floating above bottom cart bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (uiState.totalItemCount > 0) 86.dp else 18.dp)
        )

        // Floating Bottom Cart Bar
        AnimatedVisibility(
            visible = uiState.totalItemCount > 0,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            FloatingCartBar(
                itemCount = uiState.totalItemCount,
                totalNpr = uiState.grandTotalNpr,
                tableNumber = uiState.settings.tableNumber,
                onClick = viewModel::openCartDrawer
            )
        }
    }

    // Dish 3D / AR Detail Modal
    uiState.selectedDish?.let { dish ->
        DishDetailModal(
            dish = dish,
            onDismiss = viewModel::closeDishDetail,
            onAddToCart = viewModel::addToCart,
            onOpenArCamera = { viewModel.openArCamera(it) },
            onConfigureArUrl = { viewModel.openOwnerPanel(initialTab = 1, dishToEdit = it) }
        )
    }

    // Live Full-Screen AR Table Camera
    uiState.arCameraDish?.let { activeDish ->
        ArTableCameraScreen(
            activeDish = activeDish,
            allDishes = uiState.allItems,
            tableNumber = uiState.settings.tableNumber,
            onSelectDish = viewModel::selectArCameraDish,
            onAddToCart = viewModel::addToCart,
            onClose = viewModel::closeArCamera
        )
    }

    // Cart Drawer
    if (uiState.showCartDrawer) {
        CartOrderDrawer(
            uiState = uiState,
            onDismiss = viewModel::closeCartDrawer,
            onAddQty = { viewModel.addToCart(it, 1) },
            onRemoveQty = viewModel::decrementCartItem,
            onOrderTypeChange = viewModel::setOrderType,
            onNotesChange = viewModel::setSpecialNotes,
            onToggleVat = viewModel::toggleVat,
            onClearCart = viewModel::clearCart,
            onConfirmOrder = viewModel::confirmOrder
        )
    }

    // Order Summary / Bill
    if (uiState.showOrderSummary) {
        OrderSummarySheet(
            uiState = uiState,
            onDismiss = viewModel::closeOrderSummary,
            onBackToCart = viewModel::backToCartFromSummary,
            onOpenPayment = viewModel::openPaymentModal,
            onCompleteNewOrder = viewModel::clearCart
        )
    }

    // Khalti / eSewa Mockup Dialog
    uiState.activePaymentModal?.let { method ->
        PaymentMockupDialog(
            method = method,
            amountNpr = uiState.grandTotalNpr,
            orderCode = uiState.lastOrderCode,
            cafeName = uiState.settings.cafeName,
            confirmed = uiState.paymentConfirmed,
            onConfirm = viewModel::confirmPaymentMockup,
            onDismiss = viewModel::closePaymentModal
        )
    }

    // Owner Admin & QR Generator Sheet
    if (uiState.showOwnerPanel) {
        OwnerAdminSheet(
            settings = uiState.settings,
            menuItems = uiState.allItems,
            initialTab = uiState.ownerInitialTab,
            initialEditingDish = uiState.editingDish,
            onDismiss = viewModel::closeOwnerPanel,
            onSaveSettings = viewModel::updateCafeSettings,
            onApplyTableNumber = viewModel::applyTableNumber,
            onSaveDish = viewModel::saveMenuItem,
            onDeleteDish = viewModel::deleteMenuItem
        )
    }

    // Quick Table Number Switcher Dialog
    if (showQuickTableDialog) {
        QuickTableDialog(
            currentTable = uiState.settings.tableNumber,
            onDismiss = { showQuickTableDialog = false },
            onApply = {
                viewModel.applyTableNumber(it)
                showQuickTableDialog = false
            }
        )
    }
}

@Composable
private fun CafeHeaderBar(
    cafeName: String,
    tagline: String,
    tableNumber: String,
    onTableClick: () -> Unit,
    onOwnerClick: () -> Unit,
    onOpenArCamera: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cafeName,
                    style = MaterialTheme.typography.headlineLarge,
                    color = CreamText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldBright.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            // Owner / QR toggleable pill button
            GlassContainer(
                shape = RoundedCornerShape(99.dp),
                accentBorder = true,
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onOwnerClick)
                    .testTag("owner_qr_button")
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .height(48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = "Owner Console and QR Generator",
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Owner / QR",
                        style = MaterialTheme.typography.labelSmall,
                        color = CreamText
                    )
                }
            }
        }

        // Table Badge + Quick AR Camera Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0x40F59E0B), Color(0x20D97706))
                        )
                    )
                    .border(1.dp, GoldBright.copy(alpha = 0.55f), RoundedCornerShape(99.dp))
                    .clickable(onClick = onTableClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("table_badge"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.TableRestaurant,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Table ${sanitizeTableNumber(tableNumber)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldBright
                )
            }

            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(GoldBright, AmberPrimary)
                        )
                    )
                    .clickable(onClick = onOpenArCamera)
                    .padding(horizontal = 14.dp)
                    .testTag("open_ar_camera_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = "Open AR Food Camera",
                    tint = EspressoVoid,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "AR Camera",
                    style = MaterialTheme.typography.labelLarge,
                    color = EspressoVoid
                )
            }
        }
    }
}

@Composable
private fun SearchAndFilterSection(
    query: String,
    dietaryFilter: DietaryFilter,
    onQueryChange: (String) -> Unit,
    onDietaryChange: (DietaryFilter) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GlassContainer(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search menu",
                    tint = GoldBright,
                    modifier = Modifier.size(20.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search momo, burger, pizza, coffee...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StoneDim
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = CreamText),
                        cursorBrush = SolidColor(GoldBright),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input")
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = StoneMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Veg / Non-Veg / All filter pills
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DietaryFilter.entries.forEach { filter ->
                val selected = dietaryFilter == filter
                val bgColor = when {
                    selected && filter == DietaryFilter.VEG -> VegGreenBg
                    selected && filter == DietaryFilter.NON_VEG -> NonVegRedBg
                    selected -> AmberPrimary.copy(alpha = 0.22f)
                    else -> Color(0x881B140E)
                }
                val strokeColor = when {
                    selected && filter == DietaryFilter.VEG -> VegGreen
                    selected && filter == DietaryFilter.NON_VEG -> NonVegRed
                    selected -> GoldBright
                    else -> Color.White.copy(alpha = 0.14f)
                }
                val textColor = when {
                    selected && filter == DietaryFilter.VEG -> VegGreen
                    selected && filter == DietaryFilter.NON_VEG -> NonVegRed
                    selected -> GoldBright
                    else -> StoneMuted
                }

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(bgColor)
                        .border(1.dp, strokeColor, RoundedCornerShape(99.dp))
                        .clickable { onDietaryChange(filter) }
                        .padding(horizontal = 16.dp)
                        .testTag("diet_filter_${filter.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (filter != DietaryFilter.ALL) {
                            DietaryIndicator(isVeg = filter == DietaryFilter.VEG)
                        }
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTabsRow(
    selected: MenuCategory,
    onSelect: (MenuCategory) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MenuCategory.entries.forEach { category ->
            val isSelected = selected == category
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isSelected) Brush.horizontalGradient(listOf(GoldBright, AmberPrimary))
                        else Brush.horizontalGradient(listOf(EspressoElevated, Color(0xFF1A140F)))
                    )
                    .border(
                        1.dp,
                        if (isSelected) GoldBright else Color.White.copy(alpha = 0.12f),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelect(category) }
                    .padding(horizontal = 18.dp)
                    .testTag("category_tab_${category.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) EspressoVoid else CreamText
                )
            }
        }
    }
}

@Composable
private fun MenuDishCard(
    dish: MenuItemEntity,
    quantityInCart: Int,
    onCardClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Tilt3DCard(
        modifier = modifier,
        maxTiltDegrees = 10f,
        onClick = onCardClick
    ) {
        GlassContainer(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Image header with overlays
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                ) {
                    DishImage(
                        item = dish,
                        contentDescription = dish.name,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x55090705), Color.Transparent, Color(0xAA0C0906))
                                )
                            )
                    )
                    DietaryIndicator(
                        isVeg = dish.isVeg,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    )
                    if (dish.arEnabled) {
                        ArBadge(
                            compact = true,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${dish.rating}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamText
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneMuted
                        )
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = StoneMuted,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "${dish.prepTimeMinutes}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneMuted
                        )
                    }
                }

                // Text details & price / quick add
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = CreamText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = dish.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatNpr(dish.priceNpr),
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )

                        if (quantityInCart == 0) {
                            IconButton(
                                onClick = onIncrement,
                                modifier = Modifier.testTag("quick_add_${dish.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(listOf(GoldBright, AmberPrimary))
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add ${dish.name}",
                                        tint = EspressoVoid,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(AmberPrimary.copy(alpha = 0.2f))
                                    .border(1.dp, GoldBright.copy(alpha = 0.55f), RoundedCornerShape(99.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .clickable(onClick = onDecrement),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Decrease ${dish.name}",
                                        tint = CreamText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = "$quantityInCart",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright,
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .clickable(onClick = onIncrement),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Increase ${dish.name}",
                                        tint = GoldBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingCartBar(
    itemCount: Int,
    totalNpr: Int,
    tableNumber: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(GoldBright, AmberPrimary, Color(0xFFD97706))
                )
            )
            .border(1.dp, Color(0x99FFF3CC), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag("floating_cart_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(EspressoVoid),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$itemCount",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldBright
                    )
                }
                Column {
                    Text(
                        text = formatNpr(totalNpr),
                        style = MaterialTheme.typography.titleMedium,
                        color = EspressoVoid,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Table ${sanitizeTableNumber(tableNumber)} • Incl. taxes",
                        style = MaterialTheme.typography.bodySmall,
                        color = EspressoVoid.copy(alpha = 0.78f)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = null,
                    tint = EspressoVoid,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "View Order",
                    style = MaterialTheme.typography.labelLarge,
                    color = EspressoVoid
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = EspressoVoid,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickTableDialog(
    currentTable: String,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    var input by remember(currentTable) { mutableStateOf(currentTable) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EspressoElevated,
        titleContentColor = CreamText,
        title = {
            Text("Select Table Number", style = MaterialTheme.typography.headlineMedium)
        },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.take(6) },
                label = { Text("Table Number (e.g. 05)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberPrimary,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                    focusedLabelColor = GoldBright,
                    focusedTextColor = CreamText,
                    unfocusedTextColor = CreamText
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onApply(input) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberPrimary,
                    contentColor = EspressoVoid
                )
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = StoneMuted)
            }
        }
    )
}
