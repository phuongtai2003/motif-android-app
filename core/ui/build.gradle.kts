plugins {
    id("motif.shared.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.designsystem)
            implementation(projects.core.model)
            implementation(projects.core.render)
            implementation(projects.domain.design)
        }
        getByName("androidHostTest").dependencies {
            implementation(projects.core.testing)
        }
    }
}
