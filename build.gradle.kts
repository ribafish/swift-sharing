import com.gradle.develocity.agent.gradle.test.ImportJUnitXmlReports
import com.gradle.develocity.agent.gradle.test.JUnitXmlDialect

plugins {
    base
}

val testResultsDir = layout.projectDirectory.dir("test-results")

// Bridge the converter-output gaps before importing (idempotent; see postprocess.py).
val postprocess = tasks.register<Exec>("postprocess") {
    description = "Post-processes converter JUnit XML for the Develocity GENERIC dialect."
    group = "verification"
    commandLine("python3", "postprocess-all.py")
}

val importTask = tasks.register("import") {
    description = "Imports JUnit XML test results into a Develocity Build Scan."
    group = "verification"
    dependsOn(postprocess)
    // Workaround: ImportJUnitXmlReports skips when the reference task did no work,
    // and an action-less lifecycle task always reports didWork=false.
    doLast {}
}

ImportJUnitXmlReports.register(
    tasks,
    importTask,
    JUnitXmlDialect.GENERIC,
).configure {
    reports.from(
        testResultsDir.asFileTree.matching { include("**/*.xml") }
    )
}
