package dev.taiphuong.motif.core.model

enum class ComponentType {
    SCREEN,
    WIDGET,
    CARD,
    BUTTON,
    INPUT,
    TOGGLE,
    NAVIGATION,
    LIST,
    CHART,
    LOADER,
    DATE_PICKER,
    EMPTY_STATE,
}

val typesInFeed: List<ComponentType> = ComponentType.entries - ComponentType.WIDGET

val typesKnownToModels: List<ComponentType> = ComponentType.entries - ComponentType.WIDGET
