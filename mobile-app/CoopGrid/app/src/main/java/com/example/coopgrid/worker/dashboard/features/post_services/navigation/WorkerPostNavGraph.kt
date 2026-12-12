package com.example.coopgrid.worker.dashboard.features.post_services.navigation


import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.coopgrid.worker.dashboard.features.post_services.post.ui.WorkerPostRoute
import com.example.coopgrid.worker.dashboard.features.post_services.post.ui.WorkerPostScreen
import com.example.coopgrid.worker.dashboard.features.post_services.ui.WorkerPostDashboardRoute
import com.example.coopgrid.worker.dashboard.features.post_services.ui.create_post.WorkerCreatePostScreen
import com.example.coopgrid.worker.dashboard.features.post_services.ui.dummyWorkerPostsList
import com.example.coopgrid.worker.dashboard.features.post_services.ui.model.WorkerCreatePostFormState
import com.example.coopgrid.worker.dashboard.features.post_services.ui.model.WorkerPostDashboardUiState
import com.example.coopgrid.worker.dashboard.navigation.WorkerDestination

fun NavGraphBuilder.workerPostNavGraph(
    navController: NavHostController,
    bottomPadding: Dp = 0.dp
) {
    navigation(
        startDestination = WorkerPostDestination.Dashboard.route,
        route = WorkerDestination.Post.route
    ) {
        // Route 1: Post Dashboard
        composable(route = WorkerPostDestination.Dashboard.route) {
            val uiState = WorkerPostDashboardUiState(
                isLoading = false,
                postsList = dummyWorkerPostsList
            )

            WorkerPostDashboardRoute(
                onCreatePostClick = {
                    navController.navigate(WorkerPostDestination.CreatePost.route)
                },
                onPostClick = { postId ->
//                    navController.navigate(WorkerPostDestination.PostDetails.createRoute(postId))
                },
                bottomPadding = bottomPadding
            )
        }

        // Route 2: Create New Post Form Screen
        composable(route = WorkerPostDestination.CreatePost.route) {
            // Local state management for form inputs before ViewModel integration
            WorkerPostRoute(
                onNavigateBack = { navController.popBackStack() },
                onPostPublished = { createdPostId ->
                    navController.popBackStack()
                }
            )
        }

        // Route 3: Detailed Tracking View for an Individual Post
        composable(
            route = WorkerPostDestination.PostDetails.route,
            arguments = listOf(navArgument("postId") { type = NavType.StringType })
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getString("postId")

            // Placeholder view for post details & interested employers list
            // WorkerPostDetailTrackingScreen(postId = postId, onBackClick = { navController.popBackStack() })
        }
    }
}