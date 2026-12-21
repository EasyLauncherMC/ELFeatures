plugins {
    `java-library`
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(8)
}

repositories {
    maven("https://maven.minecraftforge.net/")
    maven("https://libraries.minecraft.net/")
    mavenCentral()
}

dependencies {
    compileOnly(project(":core"))
    compileOnly(project(":facade:authlib"))
    compileOnly("com.mojang:authlib:1.5.25")
    compileOnly("org.spongepowered:mixin:0.8.5")

    implementation("com.google.code.gson:gson:2.8.0")
    implementation("org.ow2.asm:asm-tree:9.1")

    compileOnlyApi(libs.lombok)
    annotationProcessor(libs.lombok)
}