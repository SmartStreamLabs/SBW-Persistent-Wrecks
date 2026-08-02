plugins {
    `java-library`
    id("net.neoforged.moddev") version "2.0.80"
}

val modId = "sbwpersistentwrecks"
val sbwVersion = "0.8.9"

base {
    archivesName.set("sbwpersistentwrecks-neoforge-1.21.1-sbw-$sbwVersion")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

sourceSets.main {
    java {
        srcDir(rootProject.file("common/src/main/java"))
        // Fabric-only persistent-data bridge; NeoForge has Entity#getPersistentData()
        exclude("com/smartstreamlabs/sbwpersistentwrecks/mixin/EntityPersistentDataMixin.java")
    }
}

neoForge {
    version = "21.1.228"
    parchment {
        minecraftVersion = "1.21.1"
        mappingsVersion = "2024.11.17"
    }
    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
    runs {
        create("client") {
            client()
        }
        create("server") {
            server()
            programArgument("--nogui")
        }
    }
}

dependencies {
    compileOnly("org.spongepowered:mixin:0.8.5")
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
    runtimeOnly("thedarkcolour:kotlinforforge-neoforge:5.10.0")
    runtimeOnly("top.theillusivec4.curios:curios-neoforge:9.2.0+1.21.1")
    runtimeOnly("software.bernie.geckolib:geckolib-neoforge-1.21.1:4.7.5")
    runtimeOnly(files(rootProject.file("../SuperbWarfare-0.8.9-1.21/build/libs/superbwarfare-0.8.9-mc1.21.1.jar")))
}

val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val replaceProperties = mapOf(
        "mod_id" to modId,
        "mod_name" to "Superb Warfare: Persistent Wrecks",
        "mod_version" to project.version,
        "mod_license" to "MIT",
        "mod_authors" to "SmartStreamLabs",
        "mod_description" to "Keeps Superb Warfare wrecks persistent after the original wreck bar reaches zero.",
        "minecraft_version_range" to "[1.21.1,1.22)",
        "neo_version_range" to "[21.1.203,)",
        "loader_version_range" to "[4,)",
        "sbw_version_range" to "[0.8.9,0.8.10)"
    )
    inputs.properties(replaceProperties)
    expand(replaceProperties)
    from("src/main/templates")
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}

sourceSets.main.get().resources.srcDir(generateModMetadata)

tasks.named("createMinecraftArtifacts") {
    dependsOn(generateModMetadata)
}

tasks.named<Jar>("jar") {
    manifest {
        attributes(
            "Specification-Title" to modId,
            "Specification-Version" to "1",
            "Implementation-Title" to project.name,
            "Implementation-Version" to project.version,
            "MixinConfigs" to "sbwpersistentwrecks.mixins.json"
        )
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
