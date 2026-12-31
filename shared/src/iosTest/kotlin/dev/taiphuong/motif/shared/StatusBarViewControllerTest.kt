package dev.taiphuong.motif.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import platform.UIKit.UIStatusBarStyleDarkContent
import platform.UIKit.UIStatusBarStyleDefault
import platform.UIKit.UIStatusBarStyleLightContent
import platform.UIKit.UIViewController
import platform.UIKit.childViewControllers

class StatusBarViewControllerTest {
    private val controller = StatusBarViewController()

    @Test
    fun `the icons of the status bar follow the shown design and return when the reel closes`() {
        assertEquals(UIStatusBarStyleDefault, controller.preferredStatusBarStyle())

        controller.hasDarkStatusBar = true
        assertEquals(UIStatusBarStyleLightContent, controller.preferredStatusBarStyle())

        controller.hasDarkStatusBar = false
        assertEquals(UIStatusBarStyleDarkContent, controller.preferredStatusBarStyle())

        controller.hasDarkStatusBar = null
        assertEquals(UIStatusBarStyleDefault, controller.preferredStatusBarStyle())
    }

    @Test
    fun `the screens are inside the controller`() {
        val screens = UIViewController()

        controller.contain(screens)

        assertEquals(listOf<Any?>(screens), controller.childViewControllers)
        assertEquals(controller, screens.parentViewController)
        assertEquals(controller.view, screens.view.superview)
    }
}
