package com.galleryflow.navigation

sealed class AppRoute(val route: String) {
    data object Flow : AppRoute("flow")
    data object Library : AppRoute("library")
    data object CreateExhibition : AppRoute("create_exhibition/{photoIds}") {
        fun createRoute(photoIds: String): String = "create_exhibition/$photoIds"
    }
    data object Gallery3D : AppRoute("gallery3d/{exhibitionId}") {
        fun createRoute(exhibitionId: String): String = "gallery3d/$exhibitionId"
    }
    data object Settings : AppRoute("settings")
}
