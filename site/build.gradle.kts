import org.teavm.gradle.api.OptimizationLevel

plugins {
    java
    id("org.teavm") version "0.17.1"
}

group = "ai.almostworking"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(teavm.libs.jsoApis)
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile> {
    options.release = 21
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
}

teavm {
    js {
        mainClass = "ai.almostworking.dpsite.Main"
        targetFileName = "dpsite.js"
        optimization = OptimizationLevel.BALANCED
    }
}

// ./gradlew site  ->  dist/ holds the finished site
tasks.register<Sync>("site") {
    group = "build"
    description = "Builds the finished site into dist/"
    from("src/main/web")
    from(tasks.generateJavaScript) {
        include("**/dpsite.js")
        eachFile { path = "dpsite.js" }
        includeEmptyDirs = false
    }
    into("dist")
}
