package com.example.ui.components

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CafeSettingsEntity
import com.example.data.MenuCategory
import com.example.data.MenuItemEntity
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CreamText
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoElevated
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.StoneMuted
import com.example.util.QrCodeGenerator
import com.example.util.buildTableMenuUrl
import com.example.util.formatNpr
import com.example.util.sanitizeTableNumber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerAdminSheet(
    settings: CafeSettingsEntity,
    menuItems: List<MenuItemEntity>,
    initialTab: Int,
    initialEditingDish: MenuItemEntity?,
    onDismiss: () -> Unit,
    onSaveSettings: (String, String, String, String, String) -> Unit,
    onApplyTableNumber: (String) -> Unit,
    onSaveDish: (MenuItemEntity) -> Unit,
    onDeleteDish: (Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var editingDish by remember(initialEditingDish) { mutableStateOf(initialEditingDish) }
    var showCreateForm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EspressoCard,
        contentColor = CreamText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Owner Console & QR",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CreamText
                    )
                    Text(
                        text = "Generate table QR codes & edit menu / AR URLs",
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneMuted
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close owner panel",
                        tint = StoneMuted
                    )
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = GoldBright,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        Box(
                            Modifier
                                .tabIndicatorOffset(tabPositions[selectedTab])
                                .height(3.dp)
                                .background(GoldBright, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        )
                    }
                },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = {
                        selectedTab = 0
                        editingDish = null
                        showCreateForm = false
                    },
                    text = { Text("QR Generator") },
                    icon = { Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Menu & AR") },
                    icon = { Icon(Icons.Rounded.RestaurantMenu, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (selectedTab == 0) {
                    QrGeneratorTab(
                        settings = settings,
                        onApplyTableNumber = onApplyTableNumber,
                        onSaveSettings = onSaveSettings
                    )
                } else {
                    if (editingDish != null || showCreateForm) {
                        DishEditorForm(
                            initialDish = editingDish,
                            onCancel = {
                                editingDish = null
                                showCreateForm = false
                            },
                            onSave = { dish ->
                                onSaveDish(dish)
                                editingDish = null
                                showCreateForm = false
                            }
                        )
                    } else {
                        MenuManagerTab(
                            settings = settings,
                            menuItems = menuItems,
                            onSaveSettings = onSaveSettings,
                            onAddNewDish = { showCreateForm = true },
                            onEditDish = { editingDish = it },
                            onDeleteDish = onDeleteDish
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QrGeneratorTab(
    settings: CafeSettingsEntity,
    onApplyTableNumber: (String) -> Unit,
    onSaveSettings: (String, String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var tableInput by remember(settings.tableNumber) { mutableStateOf(settings.tableNumber) }
    var baseUrlInput by remember(settings.baseMenuUrl) { mutableStateOf(settings.baseMenuUrl) }
    var qrCardBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val qrUrl = remember(baseUrlInput, tableInput) {
        buildTableMenuUrl(baseUrlInput, tableInput)
    }

    LaunchedEffect(settings.cafeName, tableInput, qrUrl) {
        qrCardBitmap = runCatching {
            QrCodeGenerator.generateTableCardBitmap(
                cafeName = settings.cafeName,
                tableNumber = tableInput,
                qrContent = qrUrl
            )
        }.getOrNull()
    }

    OutlinedTextField(
        value = tableInput,
        onValueChange = { tableInput = it.take(6) },
        label = { Text("Table Number") },
        placeholder = { Text("05") },
        leadingIcon = { Icon(Icons.Rounded.TableRestaurant, contentDescription = null, tint = GoldBright) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = adminFieldColors(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qr_table_input")
    )

    OutlinedTextField(
        value = baseUrlInput,
        onValueChange = { baseUrlInput = it },
        label = { Text("Menu Base Link / Deep Link") },
        placeholder = { Text("hamrocafe://menu or https://yourcafe.com") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = adminFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )

    Text(
        text = "Encoded link: $qrUrl",
        style = MaterialTheme.typography.labelSmall,
        color = GoldBright
    )

    // Live printable Table Tent QR preview
    qrCardBitmap?.let { bmp ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(EspressoVoid)
                .border(1.dp, GoldBright.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "QR code for Table ${sanitizeTableNumber(tableInput)}",
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .clip(RoundedCornerShape(16.dp))
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = {
                qrCardBitmap?.let { bmp ->
                    val res = QrCodeGenerator.saveQrToGallery(context, bmp, tableInput)
                    res.onSuccess { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }.onFailure { err ->
                        Toast.makeText(context, "Save failed: ${err.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberPrimary,
                contentColor = EspressoVoid
            ),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("save_qr_button")
        ) {
            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Save PNG", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = {
                qrCardBitmap?.let { bmp ->
                    QrCodeGenerator.shareQrImage(context, bmp, settings.cafeName, tableInput)
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("share_qr_button")
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Share QR", color = GoldBright, style = MaterialTheme.typography.labelLarge)
        }
    }

    OutlinedButton(
        onClick = {
            onApplyTableNumber(tableInput)
            onSaveSettings(
                settings.cafeName,
                settings.tagline,
                tableInput,
                settings.whatsappNumber,
                baseUrlInput
            )
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Text(
            text = "Preview App as Table ${sanitizeTableNumber(tableInput)}",
            color = CreamText,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun MenuManagerTab(
    settings: CafeSettingsEntity,
    menuItems: List<MenuItemEntity>,
    onSaveSettings: (String, String, String, String, String) -> Unit,
    onAddNewDish: () -> Unit,
    onEditDish: (MenuItemEntity) -> Unit,
    onDeleteDish: (Long) -> Unit
) {
    var cafeName by remember(settings.cafeName) { mutableStateOf(settings.cafeName) }
    var tagline by remember(settings.tagline) { mutableStateOf(settings.tagline) }
    var whatsapp by remember(settings.whatsappNumber) { mutableStateOf(settings.whatsappNumber) }

    // Branding Editor Card
    GlassContainer(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Cafe Branding & Contact",
                style = MaterialTheme.typography.titleMedium,
                color = GoldBright
            )
            OutlinedTextField(
                value = cafeName,
                onValueChange = { cafeName = it },
                label = { Text("Cafe / Restaurant Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = adminFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("owner_cafe_name_input")
            )
            OutlinedTextField(
                value = tagline,
                onValueChange = { tagline = it },
                label = { Text("Subtitle / Tagline") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = adminFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it },
                label = { Text("WhatsApp Order Number (with country code)") },
                placeholder = { Text("9779800000000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = adminFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onSaveSettings(cafeName, tagline, settings.tableNumber, whatsapp, settings.baseMenuUrl)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberPrimary,
                    contentColor = EspressoVoid
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Cafe Branding", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Menu Items (${menuItems.size})",
            style = MaterialTheme.typography.titleLarge,
            color = CreamText
        )
        Button(
            onClick = onAddNewDish,
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberPrimary,
                contentColor = EspressoVoid
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag("add_new_dish_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add Dish")
        }
    }

    menuItems.forEach { dish ->
        GlassContainer(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DishImage(
                    item = dish,
                    contentDescription = dish.name,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DietaryIndicator(isVeg = dish.isVeg)
                        Text(
                            text = dish.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = CreamText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${formatNpr(dish.priceNpr)} • ${dish.categoryEnum.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright
                        )
                        if (dish.hasRemote3DModel) {
                            Icon(
                                imageVector = Icons.Rounded.ViewInAr,
                                contentDescription = "Custom GLB linked",
                                tint = GoldBright,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = { onEditDish(dish) }) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit ${dish.name}",
                        tint = GoldBright
                    )
                }
                IconButton(onClick = { onDeleteDish(dish.id) }) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete ${dish.name}",
                        tint = NonVegRed
                    )
                }
            }
        }
    }
}

@Composable
private fun DishEditorForm(
    initialDish: MenuItemEntity?,
    onCancel: () -> Unit,
    onSave: (MenuItemEntity) -> Unit
) {
    var name by remember(initialDish) { mutableStateOf(initialDish?.name ?: "") }
    var category by remember(initialDish) {
        mutableStateOf(initialDish?.categoryEnum ?: MenuCategory.MOMO)
    }
    var priceText by remember(initialDish) { mutableStateOf(initialDish?.priceNpr?.toString() ?: "") }
    var description by remember(initialDish) { mutableStateOf(initialDish?.description ?: "") }
    var ingredients by remember(initialDish) { mutableStateOf(initialDish?.ingredients ?: "") }
    var prepMinutes by remember(initialDish) { mutableStateOf((initialDish?.prepTimeMinutes ?: 15).toString()) }
    var spiceLevel by remember(initialDish) { mutableIntStateOf(initialDish?.spiceLevel ?: 1) }
    var isVeg by remember(initialDish) { mutableStateOf(initialDish?.isVeg ?: true) }
    var isFeatured by remember(initialDish) { mutableStateOf(initialDish?.isFeatured ?: false) }
    var arEnabled by remember(initialDish) { mutableStateOf(initialDish?.arEnabled ?: true) }
    var imageUrl by remember(initialDish) { mutableStateOf(initialDish?.imageUrl ?: "") }
    var glbUrl by remember(initialDish) { mutableStateOf(initialDish?.modelGlbUrl ?: "") }
    var usdzUrl by remember(initialDish) { mutableStateOf(initialDish?.modelUsdzUrl ?: "") }

    val defaultImageKey = when (category) {
        MenuCategory.MOMO -> "momo"
        MenuCategory.BURGERS -> "burger"
        MenuCategory.PIZZA -> "pizza"
        MenuCategory.DRINKS -> "coffee"
        MenuCategory.DESSERTS -> "dessert"
        MenuCategory.ALL -> "momo"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (initialDish == null) "Add New Dish" else "Edit Dish & 3D/AR",
                style = MaterialTheme.typography.titleLarge,
                color = GoldBright
            )
            TextButton(onClick = onCancel) {
                Text("Cancel", color = StoneMuted)
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Dish Name *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Category", style = MaterialTheme.typography.labelSmall, color = StoneMuted)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MenuCategory.dishCategories.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmberPrimary,
                        selectedLabelColor = EspressoVoid
                    )
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Price (NPR रू) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = adminFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = prepMinutes,
                onValueChange = { prepMinutes = it.filter { ch -> ch.isDigit() } },
                label = { Text("Prep (min)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = adminFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = ingredients,
            onValueChange = { ingredients = it },
            label = { Text("Ingredients (comma separated)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        // Spice level chips
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Spice:", style = MaterialTheme.typography.bodyMedium, color = StoneMuted)
            listOf("None", "Mild", "Med", "Hot").forEachIndexed { idx, label ->
                FilterChip(
                    selected = spiceLevel == idx,
                    onClick = { spiceLevel = idx },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmberPrimary,
                        selectedLabelColor = EspressoVoid
                    )
                )
            }
        }

        ToggleRow("Vegetarian Dish", isVeg) { isVeg = it }
        ToggleRow("Feature in 3D Showcase", isFeatured) { isFeatured = it }
        ToggleRow("Show 3D / AR Badge", arEnabled) { arEnabled = it }

        // Optional Media & AR URLs
        Text(
            text = "MEDIA & AR 3D MODEL LINKS (OPTIONAL)",
            style = MaterialTheme.typography.labelSmall,
            color = GoldBright,
            modifier = Modifier.padding(top = 4.dp)
        )

        OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("Custom Photo URL (https://...)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = glbUrl,
            onValueChange = { glbUrl = it },
            label = { Text("3D Model URL (.glb) for Android Scene Viewer / <model-viewer>") },
            placeholder = { Text("https://.../dish.glb") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = adminFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dish_glb_url_input")
        )

        OutlinedTextField(
            value = usdzUrl,
            onValueChange = { usdzUrl = it },
            label = { Text("iOS AR Quick Look URL (.usdz)") },
            placeholder = { Text("https://.../dish.usdz") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val parsedPrice = priceText.toIntOrNull() ?: 0
                if (name.isNotBlank() && parsedPrice > 0) {
                    onSave(
                        MenuItemEntity(
                            id = initialDish?.id ?: 0L,
                            name = name.trim(),
                            category = category.name,
                            priceNpr = parsedPrice,
                            description = description.trim().ifEmpty { "Chef's freshly prepared ${name.trim()}." },
                            ingredients = ingredients.trim(),
                            prepTimeMinutes = prepMinutes.toIntOrNull()?.coerceIn(1, 120) ?: 15,
                            spiceLevel = spiceLevel,
                            isVeg = isVeg,
                            isFeatured = isFeatured,
                            rating = initialDish?.rating ?: 4.8f,
                            badgeText = initialDish?.badgeText ?: if (isFeatured) "Featured" else "",
                            imageResKey = initialDish?.imageResKey ?: defaultImageKey,
                            imageUrl = imageUrl.trim(),
                            modelGlbUrl = glbUrl.trim(),
                            modelUsdzUrl = usdzUrl.trim(),
                            arEnabled = arEnabled
                        )
                    )
                }
            },
            enabled = name.isNotBlank() && (priceText.toIntOrNull() ?: 0) > 0,
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberPrimary,
                contentColor = EspressoVoid
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_dish_button")
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Save Dish to Menu", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(EspressoElevated)
            .clickable { onChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = CreamText)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = EspressoVoid,
                checkedTrackColor = AmberPrimary
            )
        )
    }
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AmberPrimary,
    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
    focusedLabelColor = GoldBright,
    unfocusedLabelColor = StoneMuted,
    cursorColor = GoldBright,
    focusedTextColor = CreamText,
    unfocusedTextColor = CreamText
)
