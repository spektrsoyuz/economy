import net.minecrell.pluginyml.paper.PaperPluginDescription

plugins {
    id("java")
    alias(libs.plugins.shadow)
    alias(libs.plugins.lombok)
    alias(libs.plugins.plugin.yml.paper)
}

group = providers.gradleProperty("group").get()

val baseVersion = providers.gradleProperty("baseVersion").get()
val isCiRelease = providers.environmentVariable("GITHUB_EVENT_NAME").orNull == "release"
val isLocalRelease = providers.gradleProperty("release").isPresent
val tagVersion = providers.environmentVariable("GITHUB_REF_NAME").orNull?.removePrefix("v")

version = when {
    isCiRelease && !tagVersion.isNullOrBlank() -> tagVersion
    isLocalRelease -> baseVersion
    else -> "$baseVersion-SNAPSHOT"
}

repositories {
    mavenCentral()

    // Library repositories
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
    maven {
        name = "reposilite"
        url = uri("https://repo.spektrsoyuz.com/snapshots")
    }

    // Plugin repositories
    maven("https://repo.codemc.io/repository/creatorfromhell/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
}

dependencies {
    // Library dependencies
    implementation(libs.config.adapter)
    implementation(libs.configurate.hocon)
    implementation(libs.hikaricp)
    implementation(libs.bundles.jdbi)

    compileOnly(libs.paper.api)

    // Plugin dependencies
    compileOnly(libs.vault.unlocked.api)
    compileOnly(libs.placeholderapi)

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockito.core)
    testImplementation(libs.paper.api)

    testRuntimeOnly(libs.junit.platform.launcher)
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    jvmArgs("-Xshare:off")

    maxHeapSize = "1G"
}

tasks {
    build {
        dependsOn(shadowJar)
    }
    shadowJar {
        archiveClassifier.set("")
        archiveBaseName.set("economy")
        minimize()
    }
}

paper {
    name = "economy"
    version = project.version.toString()
    main = "com.spektrsoyuz.economy.EconomyPlugin"
    description = "A lightweight modern economy plugin"
    apiVersion = project.version.toString()
    website = "https://spektrsoyuz.com"
    authors = listOf("SpektrSoyuz")
    foliaSupported = true

    serverDependencies {
        // Dependencies
        register("Vault") {
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
            required = true
            joinClasspath = true
        }
        // Supported plugins
        register("PlaceholderAPI") {
            load = PaperPluginDescription.RelativeLoadOrder.AFTER
            required = false
            joinClasspath = true
        }
        register("Towny") {
            load = PaperPluginDescription.RelativeLoadOrder.AFTER
            required = false
            joinClasspath = false
        }
        register("QuickShop-Hikari") {
            load = PaperPluginDescription.RelativeLoadOrder.AFTER
            required = false
            joinClasspath = false
        }
    }

    permissions {

    }
}