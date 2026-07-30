plugins {
    java
    id("net.minecraftforge.gradle") version "[6.0.16,6.2)"
    id("org.spongepowered.mixin") version "0.7.+"
    id("org.parchmentmc.librarian.forgegradle") version "1.+"
}

val modId = "sbwpersistentwrecks"
val sbwVersion = "0.8.8"

repositories {
    flatDir {
        dirs(rootProject.file("../SuperbWarfare-0.8.8 1.20/build/libs"))
    }
    maven {
        url = uri("https://maven.theillusivec4.top/")
        content {
            includeGroup("top.theillusivec4.curios")
        }
    }
    maven {
        name = "GeckoLib"
        url = uri("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/")
        content {
            includeGroupByRegex("software\\.bernie.*")
            includeGroup("com.eliotlash.mclib")
        }
    }
    maven {
        url = uri("https://maven.shedaniel.me/")
        content {
            includeGroup("me.shedaniel.cloth")
        }
    }
}

base {
    archivesName.set("sbwpersistentwrecks-forge-1.20.1-sbw-$sbwVersion")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
}

sourceSets.main {
    java {
        srcDir(rootProject.file("common/src/main/java"))
        exclude("com/smartstreamlabs/sbwpersistentwrecks/mixin/**")
    }
}

minecraft {
    mappings("parchment", "2023.08.13-1.20.1")
    copyIdeResources.set(true)
    runs {
        all {
            workingDirectory(project.file("run"))
            property("forge.logging.console.level", "info")
            property("mixin.env.remapRefMap", "true")
            property("mixin.env.refMapRemappingFile", "${projectDir}/build/createSrgToMcp/output.srg")
            mods {
                create(modId) {
                    source(sourceSets.main.get())
                }
            }
        }
        create("client")
        create("server")
    }
}

dependencies {
    minecraft("net.minecraftforge:forge:1.20.1-47.2.0")
    runtimeOnly(fg.deobf("com.atsushio.superbwarfare:superbwarfare:1.20.1-0.8.8-unknown"))
    runtimeOnly(fg.deobf("top.theillusivec4.curios:curios-forge:5.4.2+1.20.1"))
    runtimeOnly(fg.deobf("software.bernie.geckolib:geckolib-forge-1.20.1:4.4.6"))
    runtimeOnly(fg.deobf("com.eliotlash.mclib:mclib:20"))
    runtimeOnly(fg.deobf("me.shedaniel.cloth:cloth-config-forge:11.1.106"))
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}

mixin {
    add(sourceSets.main.get(), "sbwpersistentwrecks.refmap.json")
    config("sbwpersistentwrecks.mixins.json")
    dumpTargetOnFailure = true
}

tasks.named<ProcessResources>("processResources") {
    val replaceProperties = mapOf(
        "mod_id" to modId,
        "mod_name" to "Superb Warfare: Persistent Wrecks",
        "mod_version" to project.version,
        "mod_license" to "MIT",
        "mod_authors" to "SmartStreamLabs",
        "mod_description" to "Keeps Superb Warfare wrecks persistent after the original wreck bar reaches zero.",
        "minecraft_version_range" to "[1.20.1,1.21)",
        "forge_version_range" to "[47,)",
        "loader_version_range" to "[47,)",
        "sbw_version_range" to "[0.8.8,0.8.9)"
    )
    inputs.properties(replaceProperties)
    filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta")) {
        expand(replaceProperties)
    }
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
    finalizedBy("reobfJar")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
