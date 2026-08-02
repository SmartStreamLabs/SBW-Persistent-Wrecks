pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.parchmentmc.org")
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        mavenCentral()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.parchmentmc.org")
    }
}

rootProject.name = "SuperbWarfare-Persistent-Wrecks"

// Superb Warfare original (Forge / NeoForge)
include("forge-1.20.1-sbw-0.8.8")
include("forge-1.20.1-sbw-0.8.9")
include("neoforge-1.21.1-sbw-0.8.8")
include("neoforge-1.21.1-sbw-0.8.9")

// Superb Warfare ReFabricated (Fabric)
include("fabric-1.21.1-sbw-0.8.9")
