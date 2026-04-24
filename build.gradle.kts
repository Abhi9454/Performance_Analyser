plugins {
  id("java")
  id("org.jetbrains.kotlin.jvm") version "1.9.20"
  id("org.jetbrains.intellij") version "1.16.1"
}

group = "org.performancefix.epam"
version = "2.0.0"

repositories {
  mavenCentral()
}

java {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
  implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
  implementation("com.fasterxml.jackson.core:jackson-databind:2.15.2")
  implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.15.2")
  implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.15.2")
  implementation("com.squareup.okhttp3:okhttp:4.12.0")
  implementation("org.jetbrains:annotations:24.0.1")
  implementation("org.slf4j:slf4j-api:2.0.7")
  implementation("com.github.javaparser:javaparser-core:3.25.4")
  implementation("org.apache.commons:commons-lang3:3.12.0")
  implementation("org.apache.commons:commons-math3:3.6.1")
  implementation("com.google.guava:guava:32.1.2-jre")

  testImplementation("org.junit.jupiter:junit-jupiter:5.9.3")
  testImplementation("org.mockito:mockito-core:5.4.0")
  testImplementation("org.assertj:assertj-core:3.24.2")
  testImplementation("io.mockk:mockk:1.13.7")
}

intellij {
  version.set("2023.2")
  type.set("IC")
  plugins.set(listOf("java", "Kotlin"))
}


tasks {
  withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions.jvmTarget = "17"
    kotlinOptions.freeCompilerArgs += "-Xjsr305=strict"
  }

  patchPluginXml {
    sinceBuild.set("232")
    untilBuild.set("241.*")
  }

  processResources {
    duplicatesStrategy = org.gradle.api.file.DuplicatesStrategy.EXCLUDE
  }

  test {
    useJUnitPlatform()
  }

  patchPluginXml {
    changeNotes.set("""
            <h3>Version 1.0.0 - Initial Release</h3>
            <ul>
                <li>🎉 Initial release of AI Code Performance Analyzer</li>
                <li>📊 Comprehensive performance scoring system</li>
                <li>💾 Memory usage analysis with hotspot detection</li>
                <li>🧮 Code complexity metrics (cyclomatic, cognitive)</li>
                <li>🤖 AI integration with OpenAI and Claude</li>
                <li>📋 Automatic code summary and purpose detection</li>
                <li>💡 Performance optimization suggestions</li>
                <li>
🎯 Score breakdown with improvement recommendations</li>
                <li>⚙️ Easy configuration through IDE settings</li>
                <li>🔄 Real-time analysis with progress indicators</li>
            </ul>
        """.trimIndent())
  }

  publishPlugin {
    token.set(System.getenv("PUBLISH_TOKEN"))
  }
}