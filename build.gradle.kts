plugins {
    java
    eclipse
    idea
    id("org.jetbrains.gradle.plugin.idea-ext") version "1.1.8"
    id("xyz.jpenilla.run-velocity") version "2.3.1"
    id("com.gradleup.shadow") version "9.2.2"
}

group = "let.xiaochen.watutverfix"
version = "0.1"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.viaversion.com/")
}

dependencies {
    compileOnly("com.velocitypowered:velocity-api:3.4.0-SNAPSHOT")
    annotationProcessor("com.velocitypowered:velocity-api:3.4.0-SNAPSHOT")
    implementation("net.kyori:adventure-nbt:4.17.0")
    compileOnly("com.viaversion:viaversion-api:5.5.1")
}

tasks.runVelocity {
    velocityVersion("3.4.0-SNAPSHOT")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(17)
}

/* ------ 模板生成 ------ */
val templateSource = file("src/main/templates")
val templateDest = layout.buildDirectory.dir("generated/sources/templates")
val generateTemplates by tasks.registering(Copy::class) {
    val props = mapOf("version" to project.version)
    inputs.properties(props)
    from(templateSource)
    into(templateDest)
    expand(props)
}
sourceSets.main {
    java.srcDir(generateTemplates.map { it.outputs })
}

/* IDEA / Eclipse 同步触发 */
eclipse.synchronizationTasks(generateTemplates)

/* ------ shadow ------ */
tasks.shadowJar {
    archiveBaseName.set("WatutVerFix")
    archiveClassifier.set("")
    relocate("net.kyori.adventure.nbt", "let.xiaochen.watutverfix.libs.nbt")
}