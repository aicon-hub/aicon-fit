package com.aiconhub.fit

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.aiconhub.fit.ui.FitTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-420dpi")
class ScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun vm(fresh: Boolean): AppViewModel {
        val app = RuntimeEnvironment.getApplication()
        app.filesDir.listFiles()?.forEach { it.delete() }
        val vm = AppViewModel(app)
        if (!fresh) {
            vm.settings = vm.settings.copy(onboardingDone = true)
            vm.persistSettings()
            vm.goRoot(Screen.Home)
        }
        return vm
    }

    @Test
    fun onboarding() {
        val vm = vm(fresh = true)
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/onboarding.png")
    }

    @Test
    fun home() {
        val vm = vm(fresh = false)
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/home.png")
    }

    @Test
    fun library() {
        val vm = vm(fresh = false)
        vm.goRoot(Screen.Library)
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/library.png")
    }

    @Test
    fun exerciseDetail() {
        val vm = vm(fresh = false)
        vm.push(Screen.Detail("Pushups"))
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/detail.png")
    }


    @Test
    fun filmedMountainClimbers() {
        val vm = vm(fresh = false)
        vm.push(Screen.Detail("Mountain_Climbers"))
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/mountain.png")
    }

    @Test
    fun filmedLunge() {
        val vm = vm(fresh = false)
        vm.push(Screen.Detail("Bodyweight_Walking_Lunge"))
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/lunge.png")
    }

    @Test
    fun mediaCredits() {
        val vm = vm(fresh = false)
        vm.goRoot(Screen.Settings)
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.onNodeWithText("The appearance of U.S. Department of War (DoW) visual information does not imply or constitute DoW endorsement.").performScrollTo()
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/credits.png")
    }

    @Test
    fun plans() {
        val vm = vm(fresh = false)
        vm.goRoot(Screen.Plans)
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/plans.png")
    }

    @Test
    fun planDetail() {
        val vm = vm(fresh = false)
        vm.push(Screen.PlanDetail("starter_full_body"))
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/plandetail.png")
    }

    @Test
    fun player() {
        val vm = vm(fresh = false)
        vm.startQuick("Full body A", com.aiconhub.fit.data.PlanRepo.byId("starter_full_body")!!.days[0].items)
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/player.png")
    }

    @Test
    fun playerSecondExercise() {
        val vm = vm(fresh = false)
        vm.startQuick("Full body A", com.aiconhub.fit.data.PlanRepo.byId("starter_full_body")!!.days[0].items)
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        // Finish all 3 sets of exercise 1, skipping each rest, land on exercise 2.
        repeat(3) {
            composeRule.onNodeWithText("Set done").performClick(); composeRule.waitForIdle()
            composeRule.onNodeWithText("Skip rest").performClick(); composeRule.waitForIdle()
        }
        composeRule.onNodeWithText("Pushups").assertIsDisplayed()
        composeRule.onNodeWithText("Exercise 2 of 4").assertIsDisplayed()
        composeRule.onRoot().captureRoboImage("build/roborazzi/player2.png")
    }

    @Test
    fun quiz() {
        val vm = vm(fresh = false)
        vm.push(Screen.Quiz)
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/quiz.png")
    }

    @Test
    fun settings() {
        val vm = vm(fresh = false)
        vm.goRoot(Screen.Settings)
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/settings.png")
    }

    @Test
    fun homeCyberLimeTheme() {
        val vm = vm(fresh = false)
        composeRule.setContent { FitTheme(theme = "lime", highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/theme_lime_home.png")
    }

    @Test
    fun settingsGoldThemeCustomise() {
        val vm = vm(fresh = false)
        vm.settings = vm.settings.copy(theme = "gold", themeCustom = "3:C98A3A")
        vm.goRoot(Screen.Settings)
        composeRule.setContent { FitTheme(theme = "gold", highContrast = false, themeCustom = "3:C98A3A") { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Customise Champagne Gold").performScrollTo()
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/theme_gold_settings.png")
    }

    @Test
    fun progress() {
        val vm = vm(fresh = false)
        vm.goRoot(Screen.Progress)
        composeRule.setContent { FitTheme(highContrast = false) { AppRoot(vm, showSplash = false) } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/roborazzi/progress.png")
    }
}
