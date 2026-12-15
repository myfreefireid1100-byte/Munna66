package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Light Theme Tokens
val BackgroundLight = Color(0xFFF5F7FB)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFF1F3F9)
val OutlineLight = Color(0xFFE7EAF3)
val OnSurfaceLight = Color(0xFF111827)
val OnSurfaceVariantLight = Color(0xFF6B7280)
val OnSurfaceFaintLight = Color(0xFF9AA1B1)
val PrimaryLight = Color(0xFF4F46E5)
val PrimaryContainerLight = Color(0xFFEEF0FF)

val EmeraldLight = Color(0xFF10B981)
val EmeraldContainerLight = Color(0xFFE9FBF3)
val AmberLight = Color(0xFFF59E0B)
val AmberContainerLight = Color(0xFFFFF6E5)
val RoseLight = Color(0xFFEF4444)
val RoseContainerLight = Color(0xFFFEECEC)

// Dark Theme Tokens
val BackgroundDark = Color(0xFF0B0E14)
val SurfaceDark = Color(0xFF12151F)
val SurfaceVariantDark = Color(0xFF171B27)
val OutlineDark = Color(0xFF232838)
val OnSurfaceDark = Color(0xFFF3F5FA)
val OnSurfaceVariantDark = Color(0xFF9AA1B1)
val OnSurfaceFaintDark = Color(0xFF666E82)
val PrimaryDark = Color(0xFF818CF8)
val PrimaryContainerDark = Color(0xFF1A1D3A)

val EmeraldDark = Color(0xFF34D399)
val EmeraldContainerDark = Color(0xFF0F2A22)
val AmberDark = Color(0xFFFBBF24)
val AmberContainerDark = Color(0xFF2C220E)
val RoseDark = Color(0xFFF87171)
val RoseContainerDark = Color(0xFF2C1416)

// Fixed Brand Gradients & Colors (do not theme swap)
val BkashGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFE2136E), Color(0xFFC4105E))
)
val NagadGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFF7941D), Color(0xFFE07F0F))
)
val RocketGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF8C3494), Color(0xFF6D267A))
)
val UpayGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF0066B3), Color(0xFF004E8C))
)
val UnknownGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF6366F1), Color(0xFF4F46E5))
)

// Hero Balance Card Gradient (#4338CA -> #4F46E5 -> #6366F1)
val HeroBalanceGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF4338CA), Color(0xFF4F46E5), Color(0xFF6366F1))
)
