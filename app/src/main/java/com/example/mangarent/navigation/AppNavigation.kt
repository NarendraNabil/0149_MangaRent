package com.example.mangarent.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mangarent.ui.auth.LoginScreen
import com.example.mangarent.ui.auth.RegisterScreen
import com.example.mangarent.ui.components.PlaceholderFeatureScreen
import com.example.mangarent.ui.dashboard.AdminDashboardScreen
import com.example.mangarent.ui.dashboard.MemberDashboardScreen
import com.example.mangarent.viewmodel.AuthViewModel

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by authViewModel.uiState.collectAsState()

    val isAdmin = uiState.currentUser?.role == "admin"
    val homeRoute = if (isAdmin) Routes.ADMIN_DASHBOARD else Routes.MEMBER_DASHBOARD
    val startDestination = if (uiState.isLoggedIn) homeRoute else Routes.LOGIN

    // Pindah halaman otomatis saat login / logout
    LaunchedEffect(uiState.isLoggedIn, uiState.currentUser?.role) {
        val currentRoute = navController.currentDestination?.route
        if (uiState.isLoggedIn && (currentRoute == Routes.LOGIN || currentRoute == Routes.REGISTER)) {
            navController.navigate(homeRoute) {
                popUpTo(0) { inclusive = true }
            }
        } else if (!uiState.isLoggedIn && currentRoute != Routes.LOGIN && currentRoute != Routes.REGISTER) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // --- AUTH ---
        composable(Routes.LOGIN) {
            LoginScreen(
                uiState = uiState,
                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                uiState = uiState,
                onRegisterClick = { nama, email, password, role ->
                    authViewModel.register(nama, email, password, role)
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // --- DASHBOARD ROLE-BASED ---
        composable(Routes.ADMIN_DASHBOARD) {
            AdminDashboardScreen(
                user = uiState.currentUser,
                onOpenGenres = { navController.navigate(Routes.GENRE_LIST) },
                onOpenMangas = { navController.navigate(Routes.MANGA_LIST) },
                onOpenVolumes = { navController.navigate(Routes.VOLUME_LIST) },
                onOpenRentals = { navController.navigate(Routes.RENTAL_LIST) },
                onLogoutClick = { authViewModel.logout() }
            )
        }

        composable(Routes.MEMBER_DASHBOARD) {
            MemberDashboardScreen(
                user = uiState.currentUser,
                onOpenCatalog = { navController.navigate(Routes.MANGA_LIST) },
                onOpenWishlist = { navController.navigate(Routes.WISHLIST_LIST) },
                onOpenRentals = { navController.navigate(Routes.RENTAL_LIST) },
                onOpenReceipts = { navController.navigate(Routes.RECEIPT_LIST) },
                onLogoutClick = { authViewModel.logout() }
            )
        }

        // --- FITUR UTAMA (akan diisi bertahap pada Pertemuan 13-15) ---
        composable(Routes.GENRE_LIST) {
            PlaceholderFeatureScreen(
                title = "Kelola Genre",
                description = "Fitur CRUDS Genre akan diimplementasikan di Pertemuan 13.",
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MANGA_LIST) {
            PlaceholderFeatureScreen(
                title = if (isAdmin) "Kelola Manga" else "Katalog Manga",
                description = "Fitur CRUDS Manga & Katalog akan diimplementasikan di Pertemuan 13.",
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.VOLUME_LIST) {
            PlaceholderFeatureScreen(
                title = "Kelola Volume & Stok",
                description = "Fitur CRUDS Volume & Stok akan diimplementasikan di Pertemuan 13.",
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.RENTAL_LIST) {
            PlaceholderFeatureScreen(
                title = if (isAdmin) "Kelola Transaksi Sewa" else "Riwayat Sewa",
                description = "Fitur CRUDS Transaksi Sewa akan diimplementasikan di Pertemuan 14.",
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.WISHLIST_LIST) {
            PlaceholderFeatureScreen(
                title = "Wishlist Saya",
                description = "Fitur CRUDS Wishlist akan diimplementasikan di Pertemuan 14.",
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.RECEIPT_LIST) {
            PlaceholderFeatureScreen(
                title = "Struk Tersimpan (Offline)",
                description = "Fitur Local File Storage (.txt) akan diimplementasikan di Pertemuan 15.",
                onBack = { navController.popBackStack() }
            )
        }
    }
}
