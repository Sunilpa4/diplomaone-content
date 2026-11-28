package com.diplomaone.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.diplomaone.app.ads.AdManager
import com.diplomaone.app.data.Branch
import com.diplomaone.app.data.Repository
import com.diplomaone.app.navigation.Routes
import com.diplomaone.app.ui.screens.*
import com.diplomaone.app.ui.theme.DiplomaOneTheme
import com.google.android.gms.ads.MobileAds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MobileAds.initialize(this) {}
        AdManager.preloadAppOpen(this)
        AdManager.preloadInterstitial(this)
        AdManager.preloadRewarded(this)

        setContent {
            DiplomaOneTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppRoot()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AdManager.showAppOpenIfAvailable(this)
    }
}

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val activity = LocalContext.current as? ComponentActivity

    // Helper: trigger interstitial on forward navigation (not back)
    fun forwardNavigate(route: String) {
        val act = activity ?: return navController.navigate(route)
        AdManager.showInterstitialIfPossible(act) { navController.navigate(route) }
    }

    // State for rewarded ad flow
    var rewardedPendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun showRewarded(onEarned: () -> Unit) {
        val act = activity ?: return
        rewardedPendingAction = onEarned
        AdManager.showRewarded(
            activity = act,
            onEarned = {
                rewardedPendingAction?.invoke()
                rewardedPendingAction = null
            },
            onFailed = {
                // Ad failed to load/show; give a second chance message
                rewardedPendingAction = null
            }
        )
    }

    // No banner ad at this time (per user decision). Native ads will be added inside lists later.
    Box(modifier = Modifier.fillMaxSize()) {
            NavHost(navController = navController, startDestination = Routes.BRANCHES) {

                composable(Routes.BRANCHES) {
                    BranchesScreen(onBranchClick = { branch ->
                        forwardNavigate(Routes.semesters(branch.key))
                    })
                }

                composable(
                    Routes.SEMESTERS,
                    arguments = listOf(navArgument("branchKey") { type = NavType.StringType })
                ) { backStack ->
                    val branchKey = backStack.arguments?.getString("branchKey") ?: return@composable
                    val branch = Repository.branches.firstOrNull { it.key == branchKey } ?: return@composable
                    BackHandler { navController.popBackStack() }
                    SemestersScreen(
                        branch = branch,
                        onBack = { navController.popBackStack() },
                        onSemesterClick = { sem ->
                            forwardNavigate(Routes.subjects(branchKey, sem))
                        },
                        onForward = { /* interstitial handled in forwardNavigate */ }
                    )
                }

                composable(
                    Routes.SUBJECTS,
                    arguments = listOf(
                        navArgument("branchKey") { type = NavType.StringType },
                        navArgument("sem") { type = NavType.StringType }
                    )
                ) { backStack ->
                    val branchKey = backStack.arguments?.getString("branchKey") ?: return@composable
                    val sem = backStack.arguments?.getString("sem") ?: return@composable
                    val branch = Repository.branches.firstOrNull { it.key == branchKey } ?: return@composable
                    BackHandler { navController.popBackStack() }
                    SubjectsScreen(
                        branch = branch,
                        sem = sem,
                        onBack = { navController.popBackStack() },
                        onSubjectClick = { code ->
                            forwardNavigate(Routes.sessions(branchKey, sem, code))
                        },
                        onForward = {}
                    )
                }

                composable(
                    Routes.SESSIONS,
                    arguments = listOf(
                        navArgument("branchKey") { type = NavType.StringType },
                        navArgument("sem") { type = NavType.StringType },
                        navArgument("code") { type = NavType.StringType }
                    )
                ) { backStack ->
                    val branchKey = backStack.arguments?.getString("branchKey") ?: return@composable
                    val sem = backStack.arguments?.getString("sem") ?: return@composable
                    val code = backStack.arguments?.getString("code") ?: return@composable
                    val branch = Repository.branches.firstOrNull { it.key == branchKey } ?: return@composable
                    val sessions = Repository.sessionsFor(code)
                    val subjectName = Repository.subjectName(code)
                    BackHandler { navController.popBackStack() }
                    SessionsScreen(
                        subjectName = subjectName,
                        subjectCode = code,
                        sessions = sessions,
                        onBack = { navController.popBackStack() },
                        onSessionClick = { sess ->
                            // Navigate to paper; rewarded ad gate happens inside PaperScreen
                            navController.navigate(Routes.paper(sess.code, sess.session))
                        }
                    )
                }

                composable(
                    Routes.PAPER,
                    arguments = listOf(
                        navArgument("code") { type = NavType.StringType },
                        navArgument("session") { type = NavType.StringType }
                    )
                ) { backStack ->
                    val code = backStack.arguments?.getString("code") ?: return@composable
                    val session = backStack.arguments?.getString("session") ?: return@composable
                    val paperSession = Repository.sessionsFor(code).firstOrNull { it.session == session }
                        ?: return@composable
                    val subjectName = Repository.subjectName(code)
                    BackHandler { navController.popBackStack() }
                    PaperScreen(
                        session = paperSession,
                        subjectName = subjectName,
                        onBack = { navController.popBackStack() },
                        onNeedRewardedAd = { onEarned -> showRewarded(onEarned) }
                    )
                }
            }
        }
    }
}
