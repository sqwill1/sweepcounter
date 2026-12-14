plugins {
    id("net.fabricmc.fabric-loom") version "1.14.6"
    `maven-publish`
}

version = property("mod_version") as String
group = property("maven_group") as String

base {
    archivesName.set(property("archives_base_name") as String)
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    // Minecraft 26.x uses Mojang's unobfuscated names: do not add Yarn/Intermediary mappings.
    modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
    withSourcesJar()
}

loom {
    splitEnvironmentSourceSets()
    mods {
        create("sweepcounter") {
            sourceSet(sourceSets.main.get())
            sourceSet(sourceSets.client.get())
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.encoding = "UTF-8"
}
