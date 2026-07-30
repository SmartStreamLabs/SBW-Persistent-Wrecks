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
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.parchmentmc.org")
        maven("https://maven.theillusivec4.top/")
        maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/")
        maven("https://maven.blamejared.com/")
        maven("https://maven.shedaniel.me/")
        maven("https://cursemaven.com")
        maven("https://thedarkcolour.github.io/KotlinForForge/")
        maven("https://jitpack.io")
    }
}
