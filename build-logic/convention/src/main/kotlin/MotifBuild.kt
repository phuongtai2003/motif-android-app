import com.android.build.api.dsl.CommonExtension
import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.HasHostTestsBuilder
import com.android.build.api.variant.HostTestBuilder
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

/** A library from gradle/libs.versions.toml, for example `lib("hilt-android")`. */
fun Project.lib(alias: String): Provider<MinimalExternalModuleDependency> =
    extensions.getByType<VersionCatalogsExtension>().named("libs").findLibrary(alias).get()

/** `:feature:feed:impl` becomes `dev.taiphuong.motif.feature.feed.impl`. */
fun Project.motifNamespace(): String =
    "dev.taiphuong.motif" + path.replace(':', '.').replace('-', '_')

/** Settings shared by the app and every Android library. */
fun Project.configureAndroid() {
    extensions.configure(CommonExtension::class.java) {
        compileSdk = 37
        compileSdkMinor = 1
        defaultConfig.minSdk = 31
        compileOptions.sourceCompatibility = JavaVersion.VERSION_11
        compileOptions.targetCompatibility = JavaVersion.VERSION_11
    }
    // Unit tests run once, on the debug variant only.
    extensions.configure(AndroidComponentsExtension::class.java) {
        beforeVariants(selector().withBuildType("release")) { variant ->
            (variant as? HasHostTestsBuilder)?.hostTests?.get(HostTestBuilder.UNIT_TEST_TYPE)?.enable = false
        }
    }
}

/** Lets only one KSP task run at a time. See motif.hilt.gradle.kts. */
abstract class OneKspAtATime : org.gradle.api.services.BuildService<org.gradle.api.services.BuildServiceParameters.None>
