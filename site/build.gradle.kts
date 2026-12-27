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

// Makes all pages. It is a normal Java program that runs during the build.
val pages: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

dependencies {
    "pagesImplementation"("org.commonmark:commonmark:0.24.0")
    "pagesImplementation"("org.commonmark:commonmark-ext-gfm-tables:0.24.0")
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

val makePages by tasks.registering(JavaExec::class) {
    description = "Makes the pages from ../dp-course/guide.md and src/pages"
    val guide = file("../dp-course/guide.md")
    val templates = file("src/pages/templates")
    val lessons = file("src/pages/problems")
    val out = layout.buildDirectory.dir("pages")
    inputs.file(guide)
    inputs.dir(templates)
    inputs.dir(lessons)
    outputs.dir(out)
    classpath = pages.runtimeClasspath
    mainClass = "ai.almostworking.dpsite.pages.Pages"
    doFirst { delete(out) }
    args(guide.path, templates.path, lessons.path, out.get().asFile.path)
}

// ./gradlew site  ->  dist/ holds the finished site
tasks.register<Sync>("site") {
    group = "build"
    description = "Builds the finished site into dist/"
    from("src/main/web")
    from(makePages)
    from(tasks.generateJavaScript) {
        include("**/dpsite.js")
        eachFile { path = "dpsite.js" }
        includeEmptyDirs = false
    }
    into("dist")
}
