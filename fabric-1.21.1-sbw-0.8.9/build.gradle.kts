plugins {
    idea
    `java-library`
    id("fabric-loom") version "1.13.6"
}

val modId = "sbwpersistentwrecks"
val sbwVersion = "0.8.9"

base {
    archivesName.set("sbwpersistentwrecks-fabric-1.21.1-sbw-$sbwVersion")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    withSourcesJar()
}

sourceSets.main {
    java.srcDir(rootProject.file("common/src/main/java"))
}

repositories {
    mavenCentral()
    mavenLocal()
    maven("https://maven.fabricmc.net/")
    maven {
        name = "ParchmentMC"
        url = uri("https://maven.parchmentmc.org")
    }
    maven("https://maven.terraformersmc.com/") {
        name = "Terraformers"
    }
    maven("https://maven.shedaniel.me") {
        name = "Shedaniel"
    }
    maven("https://maven.ladysnake.org/releases") {
        name = "Ladysnake"
    }
    maven("https://raw.githubusercontent.com/Fuzss/modresources/main/maven/") {
        name = "Fuzs Mod Resources"
    }
    maven("https://api.modrinth.com/maven") {
        name = "Modrinth"
    }
    maven("https://jitpack.io") {
        name = "JitPack"
    }
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/") {
        name = "GeckoLib"
        content {
            includeGroupByRegex("software\\.bernie.*")
            includeGroup("com.eliotlash.mclib")
        }
    }
    maven("https://maven.blamejared.com/") {
        name = "BlameJared"
        content {
            includeGroup("mezz.jei")
            includeGroup("vazkii.patchouli")
        }
    }
    maven("https://cursemaven.com") {
        content {
            includeGroup("curse.maven")
        }
    }
}

loom {
    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
    runs {
        named("client") {
            client()
            configName = "Fabric Minecraft Client"
            ideConfigGenerated(true)
            runDir("run")
        }
        named("server") {
            server()
            configName = "Fabric Minecraft Server"
            ideConfigGenerated(true)
            runDir("run")
        }
    }
}

idea {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    mappings(loom.layered {
        officialMojangMappings()
        parchment("org.parchmentmc.data:parchment-${property("parchment_minecraft_version")}:${property("parchment_mappings_version")}@zip")
    })

    // --- Fabric base ---
    modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_version")}")
    modImplementation("net.fabricmc:fabric-language-kotlin:${property("fabric_kotlin_version")}")

    // --- Superb Warfare ReFabricated 0.8.9 ---
    modImplementation("maven.modrinth:${property("sbw_modrinth")}")

    // --- SBW hard depends (fabric.mod.json depends) ---
    modImplementation("software.bernie.geckolib:geckolib-fabric-1.21.1:${property("geckolib_version")}")
    modImplementation("me.shedaniel.cloth:cloth-config-fabric:${property("cloth_config_version")}")
    modImplementation("dev.emi:trinkets:${property("trinkets_version")}")
    modApi("fuzs.forgeconfigapiport:forgeconfigapiport-fabric:${property("forgeconfigapiport_version")}")

    // --- SBW jar-in-jar stack (same as SuperbWarfareReFabricated) ---
    // Loom does not always surface nested jars from a modImplementation dependency for runs;
    // declare them explicitly and include() so remapping + runtime classpath are complete.
    include(modImplementation("com.github.Sh1roCu:SimpleBedrockModel-Fabric:${property("simple_bedrock_model_version")}")!!)
    include(modImplementation("fuzs.extensibleenums:extensibleenums-fabric:${property("extensibleenums_version")}")!!)
    include(modImplementation("org.ladysnake.cardinal-components-api:cardinal-components-base:${property("cardinal_components_version")}")!!)
    include(modImplementation("org.ladysnake.cardinal-components-api:cardinal-components-entity:${property("cardinal_components_version")}")!!)
    include(modApi("teamreborn:energy:${property("energy_version")}")!!)

    // --- SBW soft / integration stack from ReFabricated (runtime) ---
    modImplementation("curse.maven:jade-324717:${property("jade_file_id")}")
    modImplementation("curse.maven:better-combat-by-daedelus-639842:${property("better_combat_file_id")}")
    modImplementation("maven.modrinth:playeranimator:${property("playeranimator_version")}")
    modImplementation("curse.maven:net-music-978569:${property("net_music_file_id")}")

    modCompileOnly("mezz.jei:jei-1.21.1-fabric-api:${property("jei_version")}")
    modRuntimeOnly("mezz.jei:jei-1.21.1-fabric:${property("jei_version")}")

    modCompileOnly("vazkii.patchouli:Patchouli:${property("patchouli_version")}")
    modRuntimeOnly("vazkii.patchouli:Patchouli:${property("patchouli_version")}")

    modCompileOnly("com.github.thedeathlycow:thermoo:${property("thermoo_version")}")
    modRuntimeOnly("com.github.thedeathlycow:thermoo:${property("thermoo_version")}")

    modCompileOnly("curse.maven:real-camera-851574:${property("real_camera_id")}")

    compileOnly("com.google.code.findbugs:jsr305:3.0.2")
    runtimeOnly("com.google.code.findbugs:jsr305:3.0.2")

    // --- This addon only ---
    modCompileOnly("com.terraformersmc:modmenu:${property("modmenu_version")}")
}

tasks.withType<ProcessResources>().configureEach {
    val expandProperties = mapOf(
        "version" to project.version.toString(),
        "minecraft_version" to rootProject.property("minecraft_version").toString(),
        "loader_version" to rootProject.property("loader_version").toString(),
        "fabric_version" to rootProject.property("fabric_version").toString(),
        "mod_id" to modId,
        "mod_name" to rootProject.property("mod_name").toString(),
        "mod_license" to rootProject.property("mod_license").toString(),
        "mod_version" to rootProject.property("mod_version").toString(),
        "mod_authors" to rootProject.property("mod_authors").toString(),
        "mod_description" to rootProject.property("mod_description").toString(),
        "sbw_version" to sbwVersion
    )
    inputs.properties(expandProperties)
    filesMatching("fabric.mod.json") {
        expand(expandProperties)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
}

tasks.named<Jar>("jar") {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_${modId}" }
    }
}
