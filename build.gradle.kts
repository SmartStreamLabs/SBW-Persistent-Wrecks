plugins {
    id("java")
}

val addonVersion = "1.0.0"

allprojects {
    group = "com.smartstreamlabs.sbwpersistentwrecks"
    version = addonVersion
}

subprojects {
    repositories {
        mavenCentral()
        mavenLocal()

        // Fabric / ReFabricated
        maven("https://maven.fabricmc.net/")
        maven("https://maven.terraformersmc.com/")
        maven("https://maven.ladysnake.org/releases")
        maven("https://raw.githubusercontent.com/Fuzss/modresources/main/maven/")
        maven("https://api.modrinth.com/maven")

        // Forge / NeoForge / original SBW
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.parchmentmc.org")
        maven("https://maven.theillusivec4.top/")
        maven("https://thedarkcolour.github.io/KotlinForForge/")

        // Shared libs
        maven("https://maven.shedaniel.me/")
        maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/") {
            content {
                includeGroupByRegex("software\\.bernie.*")
                includeGroup("com.eliotlash.mclib")
            }
        }
        maven("https://maven.blamejared.com/")
        maven("https://cursemaven.com") {
            content {
                includeGroup("curse.maven")
            }
        }
        maven("https://jitpack.io")
    }
}
