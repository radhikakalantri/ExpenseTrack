package com.example.expensetracker.presentation.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

/** Maps the stable [iconKey] stored in the DB to a Material icon for display. */
fun iconForKey(iconKey: String): ImageVector = when (iconKey) {
    "restaurant" -> Icons.Filled.Restaurant
    "local_grocery_store" -> Icons.Filled.LocalGroceryStore
    "directions_car" -> Icons.Filled.DirectionsCar
    "local_gas_station" -> Icons.Filled.LocalGasStation
    "shopping_bag" -> Icons.Filled.ShoppingBag
    "home" -> Icons.Filled.Home
    "receipt_long" -> Icons.Filled.ReceiptLong
    "movie" -> Icons.Filled.Movie
    "favorite" -> Icons.Filled.Favorite
    "school" -> Icons.Filled.School
    "flight" -> Icons.Filled.Flight
    "spa" -> Icons.Filled.Spa
    "subscriptions" -> Icons.Filled.Subscriptions
    "shield" -> Icons.Filled.Shield
    "work" -> Icons.Filled.Work
    "storefront" -> Icons.Filled.Storefront
    "laptop_mac" -> Icons.Filled.LaptopMac
    "trending_up" -> Icons.Filled.TrendingUp
    "card_giftcard" -> Icons.Filled.CardGiftcard
    "replay" -> Icons.Filled.Replay
    "attach_money" -> Icons.Filled.AttachMoney
    "category" -> Icons.Filled.Category
    else -> Icons.Filled.HelpOutline
}
