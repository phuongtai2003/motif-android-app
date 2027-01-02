package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.Test

private const val GENERATION_PACKAGE = "kotlin/dev/taiphuong/motif/data/generation"
private const val ANDROID_TRANSFER =
    "data/generation/src/androidMain/$GENERATION_PACKAGE/download/HttpModelTransfer.android.kt"
private const val IOS_TRANSFER =
    "data/generation/src/iosMain/$GENERATION_PACKAGE/download/UrlSessionModelTransfer.ios.kt"
private const val WIDGET_PACKAGE = "kotlin/dev/taiphuong/motif/data/widget"
private const val ANDROID_WEATHER =
    "data/widget/src/androidMain/$WIDGET_PACKAGE/weather/HttpWeatherConnection.android.kt"
private const val IOS_WEATHER =
    "data/widget/src/iosMain/$WIDGET_PACKAGE/weather/UrlSessionWeatherConnection.ios.kt"
private val filesWithTheWeatherConnection = setOf(
    "data/widget/src/commonMain/$WIDGET_PACKAGE/weather/WeatherConnection.kt",
    "data/widget/src/commonMain/$WIDGET_PACKAGE/weather/OpenMeteoWeatherService.kt",
    ANDROID_WEATHER,
    "data/widget/src/androidMain/$WIDGET_PACKAGE/di/WidgetDataModule.android.kt",
    IOS_WEATHER,
    "data/widget/src/iosMain/$WIDGET_PACKAGE/di/WidgetDataModule.ios.kt",
)
private const val SWIFT_FORECAST = "iosApp/MotifWidget/WeatherForecast.swift"
private const val WEATHER_CREDIT =
    "feature/widget/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/widget/impl/addwidget/WeatherCredit.kt"
private val waysOutOfTheWeatherCredit =
    listOf(""""https://open-meteo.com/en/licence"""", "LocalUriHandler", "openUri(LICENCE_ADDRESS)")
private const val PLAYERS_AND_STREAMS =
    """\bMediaPlayer\b|\bAV(Player|Asset|URLAsset)\w*|\bCF(HTTP|ReadStream|WriteStream|Stream|Socket)\w*"""
private const val IOS_LIBRARIES = "build-logic/convention/src/main/kotlin/IosLibraries.kt"

class NetworkRulesTest {
    private val productionCode = readAll(productionCodeFiles)

    private val networkLibraries = fullNames("java.net", "javax.net", "android.net.http", "okhttp3", "io.ktor")

    private val urlSession = Regex("""\bNSURLSession""")

    private val weatherConnection = Regex("WeatherConnection")

    private val fullNamesOfOtherDownloaders = fullNames(
        "com.google.ai.edge.litertlm.ModelSync",
        "com.google.ai.edge.litertlm.RangeFetcher",
        "android.app.DownloadManager",
        "android.webkit",
        "MediaMetadataRetriever",
        "SocketChannel",
        "SSLCertificateSocketFactory",
        "NSURLConnection",
        "NSInputStream",
        "NSStream",
        "platform.Network",
        "platform.CFNetwork",
        "WKWebView",
        "platform.posix.socket",
        "platform.posix.connect",
        "platform.posix.getaddrinfo",
    )

    private val otherDownloaders = Regex("${fullNamesOfOtherDownloaders.pattern}|[cC]ontentsOfURL|$PLAYERS_AND_STREAMS")

    private val wildcardImports =
        Regex("""\bimport\s+(com\.google\.ai\.edge\.litertlm|android\.app|platform\.posix)\.\*""")

    private val swiftDownloaders = Regex(
        """URLSession|NSURLConnection|\bimport\s+(\w+\s+)?(Network|CFNetwork)\b|\bWebKit\b|\bAsyncImage\b""" +
            """|$PLAYERS_AND_STREAMS|\b(Input|Output)?Stream\b|\bsocket\s*\(""" +
            """|(\b[A-Z]\w*|\.init)\s*\(\s*contentsOf:|\.(lines|resourceBytes)\b""",
    )

    private val phoneLocation = Regex(
        """ACCESS_\w*LOCATION|\bLOCATION_SERVICE\b|\bandroid\.location\b|\bgms\.location\b|\bFusedLocation""" +
            """|\bLocation(Manager|Button)\b|\bCoreLocation|\bCLLocation|\bshowsUserLocation\b""" +
            """|NSLocation\w*UsageDescription|NSWidgetWantsLocation""",
    )

    private val programsAndDownloadsOfTheBuild =
        Regex("""\bProcessBuilder\b|exec\b|\bcurl\b|\bjava\.net\b|\btoURL\b""", RegexOption.IGNORE_CASE)

    private val downloadsOfXcode = Regex("""\b(curl|wget)\b""")

    private val addressOrSharedText = Regex(
        """\b(openUri|UriHandler|LocalUriHandler|LinkAnnotation|ACTION_VIEW|ACTION_SEND\w*|openURL""" +
            """|SFSafariViewController|UIActivityViewController)\b""",
    )

    private val wayOut = Regex(""""[a-z]+:[^"]*"|\bopenUri\([^)]*\)|${addressOrSharedText.pattern}""")

    private val addressOrSharedTextInSwift = Regex(
        """\bShareLink\b|\bLink\s*\(|\bUIApplication\s*\.\s*shared\s*\.\s*open\b|\.\s*open\s*\(""",
    )

    @Test
    fun `only HttpModelTransfer and HttpWeatherConnection name a network library`() {
        assertEquals(
            setOf(ANDROID_TRANSFER, ANDROID_WEATHER),
            filesThatName(networkLibraries, productionCode).toSet(),
            "The app opens a connection only to download a model and for the weather. Leave that to " +
                "HttpModelTransfer in :data:generation and HttpWeatherConnection in :data:widget.",
        )
    }

    @Test
    fun `only UrlSessionModelTransfer and UrlSessionWeatherConnection name the network library of iOS`() {
        assertEquals(
            setOf(IOS_TRANSFER, IOS_WEATHER),
            filesThatName(urlSession, productionCode).toSet(),
            "The app opens a connection only to download a model and for the weather. Leave that to " +
                "UrlSessionModelTransfer in :data:generation and UrlSessionWeatherConnection in :data:widget.",
        )
    }

    @Test
    fun `only the weather service reads through the weather connection`() {
        assertEquals(
            filesWithTheWeatherConnection,
            filesThatName(weatherConnection, productionCode).toSet(),
            "A WeatherConnection reads any address. Only OpenMeteoWeatherService uses it, with the addresses of " +
                "Open-Meteo. Ask WeatherService for the weather instead.",
        )
    }

    @Test
    fun `no file names another way to download`() {
        assertEquals(
            emptyList(),
            filesThatName(otherDownloaders, productionCode),
            "These classes open a connection of their own. Only ModelTransfer in :data:generation and " +
                "WeatherConnection in :data:widget do that.",
        )
    }

    @Test
    fun `no file imports a whole package that holds another way to download`() {
        assertEquals(
            emptyList(),
            filesThatName(wildcardImports, productionCode),
            "A wildcard import hides ModelSync, RangeFetcher, DownloadManager or socket from the rule above. " +
                "Import each class by its name.",
        )
    }

    @Test
    fun `a wildcard import of these packages is found, and an import of one class is not`() {
        val imports = listOf(
            "import com.google.ai.edge.litertlm.*",
            "import android.app.*",
            "import platform.posix.*",
            "import com.google.ai.edge.litertlm.Engine",
            "import android.app.Activity",
            "import android.app.job.*",
        )

        assertEquals(
            listOf("import com.google.ai.edge.litertlm.*", "import android.app.*", "import platform.posix.*"),
            imports.filter { wildcardImports.containsMatchIn(it) },
        )
    }

    @Test
    fun `only the forecast of the widget opens a connection in Swift`() {
        assertEquals(
            listOf(SWIFT_FORECAST),
            filesThatName(swiftDownloaders, readAll(swiftFiles)),
            "In Swift only the weather widget opens a connection, because Motif may be closed. Leave that to " +
                "WeatherForecast.swift, and call shared code for everything else.",
        )
    }

    @Test
    fun `a second Swift file that opens a connection is found`() {
        val planted = "iosApp/MotifWidget/Planted.swift"
        val swiftCode = readAll(swiftFiles) + (planted to "URLSession.shared.dataTask(with: address)")

        assertEquals(listOf(SWIFT_FORECAST, planted), filesThatName(swiftDownloaders, swiftCode))
    }

    @Test
    fun `only the credit of the weather opens an address and nothing shares a text`() {
        assertEquals(
            listOf(WEATHER_CREDIT),
            filesThatOpenAnAddressOrShare(productionCode, readAll(swiftFiles)),
            "Opening an address or sharing a text sends data out of the app. Ask the developer first.",
        )
    }

    @Test
    fun `a second file that opens an address is found`() {
        val kotlinFile = "feature/feed/impl/src/commonMain/Planted.kt"
        val swiftFile = "iosApp/iosApp/Planted.swift"

        assertEquals(
            listOf(WEATHER_CREDIT, kotlinFile, swiftFile),
            filesThatOpenAnAddressOrShare(
                productionCode + (kotlinFile to "LocalUriHandler.current.openUri(address)"),
                readAll(swiftFiles) + (swiftFile to "Link(\"Help\", destination: address)"),
            ),
        )
    }

    @Test
    fun `the credit of the weather opens only the licence of Open-Meteo`() {
        assertEquals(
            waysOutOfTheWeatherCredit,
            waysOutOf(productionCode.getValue(WEATHER_CREDIT)),
            "The credit opens one constant address, so that nothing the user typed leaves the app with it.",
        )
    }

    @Test
    fun `another address and another way out in the credit of the weather are found`() {
        val credit = productionCode.getValue(WEATHER_CREDIT)
        val faults = listOf(
            credit.replace("https://open-meteo.com/en/licence", "https://open-meteo.com/"),
            credit.replace("openUri(LICENCE_ADDRESS)", "openUri(LICENCE_ADDRESS + city.name)"),
            "$credit\nprivate const val OTHER_ADDRESS = \"http://example.org\"",
            "$credit\nprivate fun share() = Intent(Intent.ACTION_SEND)",
        )

        assertEquals(emptyList(), faults.filter { waysOutOf(it) == waysOutOfTheWeatherCredit })
    }

    @Test
    fun `every way to open an address or to share a text is found, and an address of the app is not`() {
        val offenders = listOf(
            "uriHandler.openUri(address)",
            "class Planted(private val handler: UriHandler)",
            "val handler = LocalUriHandler.current",
            "LinkAnnotation.Url(address)",
            "Intent(Intent.ACTION_VIEW, address)",
            "Intent(Intent.ACTION_SEND)",
            "Intent(Intent.ACTION_SENDTO, address)",
            "Intent(Intent.ACTION_SEND_MULTIPLE)",
            "@Environment(\\.openURL) private var openAddress",
            "UIApplication.sharedApplication.openURL(address)",
            "SFSafariViewController(url: address)",
            "UIActivityViewController(activityItems: [text], applicationActivities: nil)",
        )
        val others = listOf("Intent(context, MotifActivity::class.java)", "NSURL.fileURLWithPath(path)")

        assertEquals(offenders, (offenders + others).filter { addressOrSharedText.containsMatchIn(it) })
    }

    @Test
    fun `a link or a share button in a Swift file is found, and another view is not`() {
        val offenders = listOf(
            "Link(\"Help\", destination: address)",
            "Link(destination: address) { Text(name) }",
            "ShareLink(item: prompt)",
            "UIApplication.shared.open(address)",
            "application.open(address)",
            "scene?.open(address, options: nil)",
        )
        val others = listOf(
            "NavigationLink(\"Settings\") { SettingsView() }",
            "Text(\"Link\")",
            "UIApplication.shared.isIdleTimerDisabled = true",
            "door.opened(at: now)",
        )

        assertEquals(offenders, (offenders + others).filter { addressOrSharedTextInSwift.containsMatchIn(it) })
    }

    @Test
    fun `only IosLibraries starts a program or downloads in the build`() {
        assertEquals(
            listOf(IOS_LIBRARIES),
            filesThatName(programsAndDownloadsOfTheBuild, readAll(buildFiles)),
            "The build downloads only in IosLibraries.kt, which checks the SHA-256 of the file. Add a library to " +
                "gradle/libs.versions.toml, or put the download there with its sum.",
        )
    }

    @Test
    fun `the Xcode project downloads nothing`() {
        assertEquals(
            emptyList(),
            filesThatName(downloadsOfXcode, readAll(xcodeProjects)),
            "The build downloads only in IosLibraries.kt, which checks the SHA-256 of the file. Let the script of " +
                "the Xcode project call a Gradle task instead.",
        )
    }

    @Test
    fun `no file names the phone's location`() {
        val manifests = productionFiles.filter { it.name == "AndroidManifest.xml" }
        val filesOfXcode = swiftFiles + xcodeProjects + xcodeSettings

        assertEquals(
            emptyList(),
            filesThatName(phoneLocation, productionCode + readAll(manifests) + readAll(filesOfXcode)),
            "The weather is of a city that the user types. Motif never asks where the phone is.",
        )
    }

    @Test
    fun `every way to ask for the phone's location is found, and another place is not`() {
        val offenders = listOf(
            "<uses-permission android:name=\"android.permission.ACCESS_COARSE_LOCATION\" />",
            "<uses-permission android:name=\"android.permission.ACCESS_FINE_LOCATION\" />",
            "import android.location.Location",
            "context.getSystemService(LocationManager::class.java)",
            "import com.google.android.gms.location.LocationServices",
            "val client: FusedLocationProviderClient",
            "import platform.CoreLocation.CLLocation",
            "import CoreLocation",
            "let manager = CLLocationManager()",
            "INFOPLIST_KEY_NSLocationWhenInUseUsageDescription = \"For the weather\";",
            "context.getSystemService(Context.LOCATION_SERVICE)",
            "import CoreLocationUI",
            "LocationButton(.currentLocation) { showWeather() }",
            "<key>NSWidgetWantsLocation</key>",
            "map.showsUserLocation = true",
        )
        val others = listOf(
            "import androidx.compose.foundation.relocation.BringIntoViewRequester",
            "range.useContents { location.toLong() != NSNotFound }",
        )

        assertEquals(offenders, (offenders + others).filter { phoneLocation.containsMatchIn(it) })
    }

    @Test
    fun `a third file that names java net is found`() {
        val thirdFile = "data/widget/src/androidMain/$WIDGET_PACKAGE/Planted.android.kt"
        val files = mapOf(
            ANDROID_TRANSFER to "import java.net.URI",
            ANDROID_WEATHER to "import java.net.HttpURLConnection",
            thirdFile to "val address = java.net.URL(text)",
            "data/widget/src/androidMain/$WIDGET_PACKAGE/Other.android.kt" to "import java.io.IOException",
        )

        assertEquals(listOf(ANDROID_TRANSFER, ANDROID_WEATHER, thirdFile), filesThatName(networkLibraries, files))
    }

    @Test
    fun `a second file that names NSURLSession is found`() {
        val secondFile = "data/generation/src/iosMain/$GENERATION_PACKAGE/Planted.ios.kt"
        val files = mapOf(
            IOS_TRANSFER to "import platform.Foundation.NSURLSession",
            secondFile to "val session = NSURLSession.sharedSession",
            "data/generation/src/iosMain/$GENERATION_PACKAGE/IosDevice.ios.kt" to "import platform.Foundation.NSURL",
        )

        assertEquals(listOf(IOS_TRANSFER, secondFile), filesThatName(urlSession, files))
    }

    @Test
    fun `another file that names the weather connection is found`() {
        val files = mapOf(
            "data/widget/src/commonMain/$WIDGET_PACKAGE/Planted.kt" to
                "class Planted(private val to: WeatherConnection)",
            "data/widget/src/androidMain/$WIDGET_PACKAGE/Planted.android.kt" to "HttpWeatherConnection().read(address)",
            "data/widget/src/commonMain/$WIDGET_PACKAGE/Other.kt" to "class Other(private val service: WeatherService)",
        )

        assertEquals(files.keys.take(2), filesThatName(weatherConnection, files))
    }

    @Test
    fun `every other way of Android to connect is found, and a file of the device is not`() {
        val connections = listOf(
            "android.media.MediaPlayer().setDataSource(address)",
            "android.media.MediaMetadataRetriever().setDataSource(address, headers)",
            "android.net.SSLCertificateSocketFactory.getDefault(0).createSocket(host, 443)",
            "java.nio.channels.SocketChannel.open()",
        )
        val others = listOf("import java.io.InputStream", "import java.nio.channels.FileChannel")

        assertEquals(connections, (connections + others).filter { otherDownloaders.containsMatchIn(it) })
    }

    @Test
    fun `every other way of iOS to connect is found, and a file of the device is not`() {
        val connections = listOf(
            "NSURLConnection.sendAsynchronousRequest(request)",
            "NSData.dataWithContentsOfURL(address)",
            "NSData.create(contentsOfURL = address)",
            "NSString.stringWithContentsOfURL(address)",
            "NSDictionary.dictionaryWithContentsOfURL(address)",
            "import platform.Network.nw_connection_create",
            "import platform.CFNetwork.CFHTTPMessageCreateRequest",
            "import platform.WebKit.WKWebView",
            "import platform.posix.socket",
            "NSInputStream.inputStreamWithURL(address)",
            "NSStream.getStreamsToHostWithName(host, 443, reading, writing)",
            "platform.CoreFoundation.CFStreamCreatePairWithSocketToHost(null, host, port, reading, writing)",
            "AVPlayer(uRL = address)",
            "AVURLAsset.URLAssetWithURL(address, null)",
        )
        val others = listOf(
            "NSData.dataWithContentsOfFile(path)",
            "import platform.posix.uname",
            "import platform.CoreFoundation.CFStringRef",
        )

        assertEquals(connections, (connections + others).filter { otherDownloaders.containsMatchIn(it) })
    }

    @Test
    fun `a Swift file that opens a connection is found, and other Swift code is not`() {
        val connections = listOf(
            "URLSession.shared.dataTask(with: address)",
            "import Network",
            "import struct Network.NWEndpoint",
            "import WebKit",
            "AsyncImage(url: address)",
            "try Data(contentsOf: address)",
            "try String(contentsOf: address, encoding: .utf8)",
            "for try await line in address.lines {",
            "for try await byte in address.resourceBytes {",
            "NSURLConnection(request: request, delegate: self)",
            "import CFNetwork",
            "CFHTTPMessageCreateRequest(nil, method, address, version)",
            "CFReadStreamCreateForHTTPRequest(nil, message)",
            "CFStreamCreatePairWithSocketToHost(nil, host, port, &reading, &writing)",
            "Stream.getStreamsToHost(withName: host, port: 443, inputStream: &reading, outputStream: &writing)",
            "InputStream(url: address)",
            "CFSocketCreate(nil, family, type, protocol, flags, callback, nil)",
            "let connection = socket(AF_INET, SOCK_STREAM, 0)",
            "let data: Data = try .init(contentsOf: address)",
            "AVPlayer(url: address)",
            "AVAsset(url: address)",
            "AVPlayerItem(url: address)",
            "import MediaPlayer",
        )
        val others = listOf("import SwiftUI", "names.append(contentsOf: otherNames)", "Text(proof).lineLimit(2)")

        assertEquals(connections, (connections + others).filter { swiftDownloaders.containsMatchIn(it) })
    }

    @Test
    fun `a build file that starts a program or downloads is found, and a dependency is not`() {
        val offenders = mapOf(
            "app/build.gradle.kts" to "tasks.register<Exec>(\"fetch\") { commandLine(\"wget\", address) }",
            "shared/build.gradle.kts" to "providers.exec { commandLine(\"git\", \"log\") }",
            "data/generation/build.gradle.kts" to "uri(address).toURL().openStream()",
            "build-logic/convention/src/main/kotlin/Planted.kt" to "ProcessBuilder(\"wget\", address).start()",
            "build-logic/convention/src/main/kotlin/motif.planted.gradle.kts" to "import java.net.URI",
        )
        val others = mapOf(
            "build.gradle.kts" to "plugins { id(\"motif.spotless\") }",
            "domain/design/build.gradle.kts" to "implementation(libs.koin.core)",
        )

        assertEquals(offenders.keys.toList(), filesThatName(programsAndDownloadsOfTheBuild, offenders + others))
    }

    @Test
    fun `an Xcode project with a script that downloads is found, and one that calls Gradle is not`() {
        val offenders = mapOf(
            "iosApp/first.xcodeproj/project.pbxproj" to "shellScript = \"curl https://example.org | sh\\n\";",
            "iosApp/second.xcodeproj/project.pbxproj" to "shellScript = \"wget https://example.org\\n\";",
        )
        val others = mapOf(
            "iosApp/iosApp.xcodeproj/project.pbxproj" to "shellScript = \"./gradlew :shared:embed\\n\";",
        )

        assertEquals(offenders.keys.toList(), filesThatName(downloadsOfXcode, offenders + others))
    }

    @Test
    fun `a rule that finds no file to read fails`() {
        assertFailsWith<AssertionError> { readAll(emptyList()) }
    }

    @Test
    fun `Kotlin and Java files of every source folder that is not a test folder are read`() {
        val productionPaths = listOf(
            "app/src/main/kotlin/dev/taiphuong/motif/Example.kt",
            "app/src/main/java/dev/taiphuong/motif/Example.java",
            "app/src/debug/kotlin/dev/taiphuong/motif/Example.kt",
            "app/src/release/kotlin/dev/taiphuong/motif/Example.kt",
            "domain/design/src/commonMain/kotlin/dev/taiphuong/motif/domain/design/Example.kt",
            "domain/design/src/androidMain/kotlin/dev/taiphuong/motif/domain/design/Example.android.kt",
            "domain/design/src/iosMain/kotlin/dev/taiphuong/motif/domain/design/Example.ios.kt",
        )
        val otherPaths = listOf(
            "app/src/test/kotlin/dev/taiphuong/motif/ExampleTest.kt",
            "app/src/testDebug/kotlin/dev/taiphuong/motif/ExampleTest.kt",
            "app/src/androidTest/kotlin/dev/taiphuong/motif/ExampleTest.kt",
            "domain/design/src/commonTest/kotlin/dev/taiphuong/motif/domain/design/ExampleTest.kt",
            "domain/design/src/androidHostTest/kotlin/dev/taiphuong/motif/domain/design/ExampleTest.kt",
            "domain/design/src/iosSimulatorArm64Test/kotlin/dev/taiphuong/motif/domain/design/ExampleTest.kt",
            "app/build.gradle.kts",
        )

        assertEquals(productionPaths, (productionPaths + otherPaths).filter { isProductionSource(it) })
    }

    @Test
    fun `folders named docs, engine and cipher are skipped only at the top of the project`() {
        val foldersWithProductionCode = listOf(
            "domain/docs",
            "core/engine",
            "core/cipher",
            "domain/docs/src/main/kotlin",
            "core/render/src/commonMain/kotlin/dev/taiphuong/motif/build",
            "core/render/src/commonMain/kotlin/dev/taiphuong/motif/docs",
        )
        val skippedFolders =
            listOf("docs", "engine", "cipher", "core/model/build", ".git", "iosApp/iosApp.xcodeproj/xcuserdata")

        assertEquals(
            foldersWithProductionCode,
            (foldersWithProductionCode + skippedFolders).filter { mayHoldProductionCode(it) },
        )
    }

    private fun fullNames(vararg names: String) =
        Regex(names.joinToString(separator = "|", prefix = """\b(""", postfix = """)\b""") { Regex.escape(it) })

    private fun filesThatOpenAnAddressOrShare(kotlinCode: Map<String, String>, swiftCode: Map<String, String>) =
        filesThatName(addressOrSharedText, kotlinCode + swiftCode) +
            filesThatName(addressOrSharedTextInSwift, swiftCode)

    private fun waysOutOf(text: String): List<String> {
        val withoutImports = text.lines().filterNot { it.startsWith("import ") }.joinToString("\n")
        return wayOut.findAll(withoutImports).map { it.value }.toList()
    }
}
