import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
	id("net.fabricmc.fabric-loom")
	id("org.jetbrains.kotlin.jvm") version "2.5.0"
	id("org.jetbrains.kotlin.plugin.compose") version "2.5.0"
}

repositories {
	google()
	maven("https://repo.polyfrost.org/releases")
	maven("https://maven.terraformersmc.com/releases/") // modmenu, pulled in by OneConfig
}

loom {
	splitEnvironmentSourceSets()

	mods {
		register("overlay-mod") {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
	}
}

dependencies {
	val minecraftVersion = providers.gradleProperty("minecraft_version").get()
	minecraft("com.mojang:minecraft:$minecraftVersion")
	implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")

	implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
	implementation("net.fabricmc:fabric-language-kotlin:${providers.gradleProperty("fabric_kotlin_version").get()}")

	val oneConfigModLoader = "fabric"
	val oneConfigVersion = "1.9.3"
	implementation("org.polyfrost.oneconfig:$minecraftVersion-$oneConfigModLoader:$oneConfigVersion") {
		exclude(group = "maven.modrinth", module = "hypixel-mod-api")
	}
}

tasks.processResources {
	val version = version
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 25
}

kotlin {
	compilerOptions {
		jvmTarget = JvmTarget.JVM_25
	}
}

java {
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_25
	targetCompatibility = JavaVersion.VERSION_25
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}
