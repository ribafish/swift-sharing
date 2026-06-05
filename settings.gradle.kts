import java.net.HttpURLConnection
import java.net.URI

plugins {
    id("com.gradle.develocity") version "4.4.2"
    id("com.gradle.common-custom-user-data-gradle-plugin") version "2.6.0"
}

rootProject.name = "swift-sharing"

develocity {
    server = "https://ge.solutions-team.gradle.com"
    buildScan {
        tag("ios-test-import")
        value("ios.source", "swift-test")
        buildScanPublished {
            // Single post-publish check: the iOS import beta can produce scans whose test
            // model is broken server-side. One verification request - no retries; if it
            // fails, the build fails.
            val keysFile = java.io.File(System.getProperty("user.home"), ".gradle/develocity/keys.properties")
            val key = keysFile.readLines()
                .firstOrNull { it.startsWith("ge.solutions-team.gradle.com=") }
                ?.substringAfter("=")
                ?: throw GradleException("No access key for ge.solutions-team.gradle.com in ${keysFile}")
            Thread.sleep(8_000) // allow ingest to complete
            val url = URI("https://ge.solutions-team.gradle.com/api/builds/$buildScanId/gradle-test-performance").toURL()
            val conn = url.openConnection() as HttpURLConnection
            conn.setRequestProperty("Authorization", "Bearer $key")
            val code = conn.responseCode
            if (code != 200) {
                conn.disconnect()
                throw GradleException("Imported scan $buildScanId has a broken test model (HTTP $code).")
            }
            val body = conn.inputStream.bufferedReader().readText()
            conn.disconnect()
            val classes = Regex("\"testClassesCount\":(\\d+)").find(body)?.groupValues?.get(1)?.toInt() ?: 0
            if (classes == 0) {
                throw GradleException("Scan $buildScanId published but contains no test data.")
            }
            println("Import verified: $classes test classes in scan $buildScanId")
        }
    }
}
