plugins {
    id("org.jetbrains.kotlinx.kover")
}

kover.reports {
    filters.excludes {
        classes("*DataModule*", "*DomainModule*")
    }
    verify.rule {
        minBound(80)
    }
}
