import unittest
from unittest import mock
from xml.etree.ElementTree import Element

import frame_times

CARD = Element("node", {"text": "Tidal Glass", "content-desc": "Tidal Glass, music player", "bounds": "[0,0][50,50]"})


def leave_button(text):
    return Element("node", {"text": text, "bounds": "[10,20][30,40]"})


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


class LeaveChooseModelTest(unittest.TestCase):
    def test_the_button_is_tapped_when_the_screen_shows(self):
        device = device_showing(leave_button("Not now"))
        frame_times.leave_choose_model(device)
        device.tap.assert_called_once_with((10, 20, 30, 40))

    def test_nothing_is_tapped_when_feed_shows(self):
        device = device_showing(CARD)
        frame_times.leave_choose_model(device)
        device.tap.assert_not_called()


if __name__ == "__main__":
    unittest.main()
