plugins {
    id("net.fabricmc.fabric-loom") version "1.19.4"
}

version = "${property("mod_version")}+${property("minecraft_version")}"
group = property("maven_group").toString()

base {
    archivesName = property("archives_name").toString()
}

repositories {
    maven("https://maven.terraformersmc.com/releases/") {
        content { includeGroup("com.terraformersmc") }
    }
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")

    compileOnly("com.terraformersmc:modmenu:${property("modmenu_version")}") {
        isTransitive = false
    }

    testImplementation(platform("org.junit:junit-bom:${property("junit_version")}"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

sourceSets.main {
    java.srcDir(rootProject.file("compat/${property("minecraft_version")}/java"))
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 25
    options.compilerArgs.addAll(listOf("-Xlint:deprecation", "-Xlint:removal", "-Xlint:unchecked"))
}

tasks.processResources {
    val replacements = mapOf(
        "version" to project.version.toString(),
        "fabric_loader_range" to project.property("fabric_loader_range").toString(),
        "minecraft_range" to project.property("minecraft_range").toString(),
        "modrinth_slug" to project.property("modrinth_slug").toString()
    )
    inputs.properties(replacements)
    filesMatching("fabric.mod.json") {
        expand(replacements)
    }
}

tasks.test {
    useJUnitPlatform()
}
