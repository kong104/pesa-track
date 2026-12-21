package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.TransactionCategory
import com.example.ui.theme.CatAirtimeInk
import com.example.ui.theme.CatAirtimeTint
import com.example.ui.theme.CatBusinessInk
import com.example.ui.theme.CatBusinessTint
import com.example.ui.theme.CatFoodInk
import com.example.ui.theme.CatFoodTint
import com.example.ui.theme.CatTransportInk
import com.example.ui.theme.CatTransportTint
import com.example.ui.theme.CatWifiInk
import com.example.ui.theme.CatWifiTint

data class CategoryVisual(
    val icon: ImageVector,
    val tint: Color,
    val container: Color
)

fun TransactionCategory.visual(): CategoryVisual = when (this) {
    TransactionCategory.FOOD -> CategoryVisual(
        icon = Icons.Outlined.Restaurant,
        tint = CatFoodInk,
        container = CatFoodTint
    )
    TransactionCategory.TRANSPORT -> CategoryVisual(
        icon = Icons.Outlined.DirectionsCar,
        tint = CatTransportInk,
        container = CatTransportTint
    )
    TransactionCategory.WIFI -> CategoryVisual(
        icon = Icons.Outlined.Wifi,
        tint = CatWifiInk,
        container = CatWifiTint
    )
    TransactionCategory.BUSINESS -> CategoryVisual(
        icon = Icons.Outlined.Storefront,
        tint = CatBusinessInk,
        container = CatBusinessTint
    )
    TransactionCategory.AIRTIME -> CategoryVisual(
        icon = Icons.Outlined.PhoneAndroid,
        tint = CatAirtimeInk,
        container = CatAirtimeTint
    )
}
