package com.andronil.newsdev.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class EmptyStateTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun emptyState_displaysMessage() {
        val testMessage = "Test Message"
        composeTestRule.setContent {
            EmptyState(message = testMessage)
        }

        composeTestRule.onNodeWithText(testMessage).assertIsDisplayed()
    }

    @Test
    fun emptyState_showsActionButton_andCallsOnClick() {
        val actionText = "Retry"
        val onActionClick: () -> Unit = mock()
        
        composeTestRule.setContent {
            EmptyState(
                message = "Error",
                actionText = actionText,
                onActionClick = onActionClick
            )
        }

        composeTestRule.onNodeWithText(actionText).assertIsDisplayed().performClick()
        verify(onActionClick).invoke()
    }
}
