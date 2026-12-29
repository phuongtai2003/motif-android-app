package dev.taiphuong.motif.shared.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import kotlinx.serialization.PolymorphicSerializer

@Composable
internal actual fun rememberSavedBackStack(firstKey: NavKey): NavBackStack<NavKey> =
    rememberNavBackStack(savedNavKeys, firstKey)

@Composable
internal actual fun rememberSavedDestination(first: NavKey): MutableState<NavKey> =
    rememberSerializable(configuration = savedNavKeys, stateSerializer = PolymorphicSerializer(NavKey::class)) {
        mutableStateOf(first)
    }
