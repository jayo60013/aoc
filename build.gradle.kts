plugins {
    id("java")
}

group = "com.aoc"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.google.guava:guava:33.8.0-jre")
    compileOnly("org.projectlombok:lombok:1.18.42")
    annotationProcessor("org.projectlombok:lombok:1.18.42")
    testCompileOnly("org.projectlombok:lombok:1.18.42")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.42")
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.assertj:assertj-core:3.27.7")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStandardStreams = true
    }
}

val checkProgressInputs = tasks.register<Exec>("checkProgressInputs") {
    workingDir = projectDir
    commandLine("python3", "-m", "scripts.generate_progress", "--check-inputs")
}

val cleanProgressTestResults = tasks.register("cleanProgressTestResults") {
    dependsOn(checkProgressInputs)
    doLast {
        if (gradle.startParameter.taskRequests.flatMap { it.args }
                .any { it == "--tests" || it.startsWith("--tests=") }) {
            throw GradleException("Progress reports require an unfiltered test run; remove --tests.")
        }
        listOf("testPart1", "testPart2").forEach { task ->
            val results = layout.buildDirectory.dir("test-results/$task").get().asFile
            if (results.exists() && !delete(results)) {
                throw GradleException("Could not remove stale test results: $results")
            }
        }
    }
}

val progressTests = listOf(1, 2).map { part ->
    tasks.register<Test>("testPart$part") {
        group = "verification"
        description = "Runs Advent of Code part $part tests for progress reporting."
        dependsOn(cleanProgressTestResults)
        testClassesDirs = sourceSets.test.get().output.classesDirs
        classpath = sourceSets.test.get().runtimeClasspath
        useJUnitPlatform()
        ignoreFailures = true
        outputs.upToDateWhen { false }
        outputs.cacheIf { false }
        filter {
            includeTestsMatching("*testSolvePart$part")
            isFailOnNoMatchingTests = false
        }
    }
}

tasks.register<Exec>("generateProgressReport") {
    group = "aoc"
    description = "Runs puzzle tests and generates the JSON progress report and SVG dashboard."
    dependsOn(progressTests, cleanProgressTestResults, checkProgressInputs)
    outputs.file(layout.buildDirectory.file("reports/progress/progress.json"))
    outputs.file(layout.projectDirectory.file("docs/progress.svg"))
    outputs.upToDateWhen { false }
    workingDir = projectDir
    commandLine("python3", "-m", "scripts.generate_progress")
    doFirst {
        if (!checkProgressInputs.get().state.executed || checkProgressInputs.get().state.skipped ||
            !cleanProgressTestResults.get().state.executed ||
            cleanProgressTestResults.get().state.skipped ||
            progressTests.any { !it.get().state.executed || it.get().state.skipped || !it.get().state.didWork }) {
            throw GradleException("Progress reports require both fresh, unfiltered test runs.")
        }
    }
}

tasks.register("newDay") {
    group = "aoc"
    description = "Scaffolds a new day: ./gradlew newDay -Pyear=2026 -Pday=2"

    doLast {
        val year = (project.findProperty("year") as String?)
            ?.takeIf { it.matches(Regex("[1-9][0-9]{3}")) }
            ?: throw GradleException("Usage: ./gradlew newDay -Pyear=<four-digit year> -Pday=<1-25>")
        val day = (project.findProperty("day") as String?)?.toIntOrNull()
            ?.takeIf { it in 1..25 }
            ?: throw GradleException("Usage: ./gradlew newDay -Pyear=<four-digit year> -Pday=<1-25>")
        val name = "Day%02d".format(day)
        val pkg = name.lowercase()
        val yearPkg = "y$year"
        val main = file("src/main/java/com/aoc/$yearPkg/$pkg/$name.java")
        val test = file("src/test/java/com/aoc/$yearPkg/$pkg/${name}Test.java")
        val resources = file("src/test/resources/$yearPkg/$pkg")

        if (main.exists() || test.exists()) throw GradleException("$yearPkg/$name already exists")

        main.parentFile.mkdirs()
        test.parentFile.mkdirs()
        resources.mkdirs()
        File(resources, "sample").createNewFile()
        File(resources, "input").createNewFile()

        main.writeText(
            """
            |package com.aoc.$yearPkg.$pkg;
            |
            |import com.aoc.Day;
            |import java.util.List;
            |
            |public class $name implements Day<Integer> {
            |
            |  @Override
            |  public Integer solvePart1(final List<String> input) {
            |    return -1;
            |  }
            |
            |  @Override
            |  public Integer solvePart2(final List<String> input) {
            |    return -1;
            |  }
            |}
            |""".trimMargin()
        )

        test.writeText(
            """
            |package com.aoc.$yearPkg.$pkg;
            |
            |import static org.assertj.core.api.Assertions.assertThat;
            |
            |import com.aoc.Input;
            |import java.util.List;
            |import org.junit.jupiter.params.ParameterizedTest;
            |import org.junit.jupiter.params.provider.CsvSource;
            |
            |public class ${name}Test {
            |
            |  private final $name day = new $name();
            |
            |  @ParameterizedTest
            |  @CsvSource({"sample,0", "input,0"})
            |  void testSolvePart1(final String fileName, final int expected) {
            |    // Given
            |    final List<String> input = Input.lines(getClass(), fileName);
            |
            |    // When
            |    final int actual = day.solvePart1(input);
            |
            |    // Then
            |    assertThat(actual).isEqualTo(expected);
            |  }
            |
            |  @ParameterizedTest
            |  @CsvSource({"sample,0", "input,0"})
            |  void testSolvePart2(final String fileName, final int expected) {
            |    // Given
            |    final List<String> input = Input.lines(getClass(), fileName);
            |
            |    // When
            |    final int actual = day.solvePart2(input);
            |
            |    // Then
            |    assertThat(actual).isEqualTo(expected);
            |  }
            |}
            |""".trimMargin()
        )

        println(
            "Created $name: ${main.relativeTo(projectDir)}, ${test.relativeTo(projectDir)}, ${
                resources.relativeTo(
                    projectDir
                )
            }/{sample,input}"
        )
    }
}
