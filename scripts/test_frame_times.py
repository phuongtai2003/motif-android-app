import unittest
from unittest import mock
from xml.etree.ElementTree import Element

import frame_times

CARD = Element("node", {"text": "Tidal Glass", "content-desc": "Tidal Glass, music player", "bounds": "[0,0][50,50]"})


def leave_button(text):
    return Element("node", {"text": text, "bounds": "[10,20][30,40]"})


def welcome_button():
    return Element("node", {"text": "Skip", "bounds": "[50,60][70,80]"})


def device_showing(*nodes):
    device = mock.create_autospec(frame_times.Device, instance=True)
    device.nodes.return_value = nodes
    return device


class LeaveButtonTest(unittest.TestCase):
    def test_both_texts_of_the_button_are_found(self):
        for text in ("Not now", "Open Motif"):
            with self.subTest(text):
                self.assertTrue(frame_times.is_leave_button(leave_button(text)))

    def test_no_other_node_is_the_button(self):
        for text in ("Download", "Open Motif later", ""):
            with self.subTest(text):
                self.assertFalse(frame_times.is_leave_button(leave_button(text)))


class LeaveFirstScreensTest(unittest.TestCase):
    def test_the_button_is_tapped_when_the_screen_shows(self):
        device = device_showing(leave_button("Not now"))
        frame_times.leave_first_screens(device)
        device.tap.assert_called_once_with((10, 20, 30, 40))

    def test_nothing_is_tapped_when_feed_shows(self):
        device = device_showing(CARD)
        frame_times.leave_first_screens(device)
        device.tap.assert_not_called()

    @mock.patch("frame_times.time.sleep")
    def test_skip_on_welcome_and_then_not_now_are_tapped(self, _):
        device = device_showing()
        device.nodes.side_effect = [[welcome_button()], [leave_button("Not now")]]
        frame_times.leave_first_screens(device)
        self.assertEqual([mock.call((50, 60, 70, 80)), mock.call((10, 20, 30, 40))], device.tap.call_args_list)

    @mock.patch("frame_times.time.sleep")
    def test_skip_on_welcome_leads_to_feed_when_the_question_was_answered(self, _):
        device = device_showing()
        device.nodes.side_effect = [[welcome_button()], [CARD]]
        frame_times.leave_first_screens(device)
        device.tap.assert_called_once_with((50, 60, 70, 80))


if __name__ == "__main__":
    unittest.main()
