package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.model.BackgroundCategory
import com.example.model.FontStyle
import com.example.model.SubtitleStyle
import com.example.ui.components.ReelRenderer
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun quran_reels_renderer_screenshot() {
        composeTestRule.setContent { 
            MyApplicationTheme { 
                ReelRenderer(
                    category = BackgroundCategory.SUNSET,
                    arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    englishText = "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
                    isPlaying = false,
                    vocalProgress = 0.5f,
                    speedMultiplier = 1.0f,
                    fontStyle = FontStyle.CLASSIC_CALLIGRAPHY,
                    subtitleStyle = SubtitleStyle.WORD_EXPLOSION,
                    customGlowColor = Color(0xFFD4AF37)
                )
            } 
        }

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
    }
}
