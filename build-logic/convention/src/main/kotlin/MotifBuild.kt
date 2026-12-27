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

const val COMPILE_SDK = 37
const val COMPILE_SDK_MINOR = 1
const val MIN_SDK = 31

/** A library from gradle/libs.versions.toml, for example `lib("androidx-compose-ui")`. */
fun Project.lib(alias: String): Provider<MinimalExternalModuleDependency> =
    extensions.getByType<VersionCatalogsExtension>().named("libs").findLibrary(alias).get()

/** `:feature:feed:impl` becomes `dev.taiphuong.motif.feature.feed.impl`. */
fun Project.motifNamespace(): String =
    "dev.taiphuong.motif" + path.replace(':', '.').replace('-', '_')

/** Settings shared by the app and every Android library. */
fun Project.configureAndroid() {
    extensions.configure(CommonExtension::class.java) {
        compileSdk = COMPILE_SDK
        compileSdkMinor = COMPILE_SDK_MINOR
        defaultConfig.minSdk = MIN_SDK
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
