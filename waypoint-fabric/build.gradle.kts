plugins {
	id("net.fabricmc.fabric-loom")
	`maven-publish`
	id("com.modrinth.minotaur")
	id("net.darkhax.curseforgegradle")
}

repositories {
	maven("https://maven.fabricmc.net/")
	maven("https://maven.terraformersmc.com/")

	gradlePluginPortal()
	mavenCentral()
}

loom {
	splitEnvironmentSourceSets()

	mods {
		register("waypoint-fabric") {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
	}
}

dependencies {
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
	implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")
	implementation("com.terraformersmc:modmenu:${providers.gradleProperty("modmenu_version").get()}")
	implementation(project(":common"))
	// Bundle common and its storage deps into the mod jar
	include(project(":common"))
	include(libs.com.zaxxer.hikaricp)
	include(libs.org.xerial.sqlite.jdbc)
	// Fabric API. This is technically optional, but you probably want it anyway.
	implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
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

java {
	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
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

// configure the maven publication
publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
		// Add repositories to publish to here.
		// Notice: This block does NOT have the same function as the block in the top level.
		// The repositories here will be used for publishing your artifact, not for
		// retrieving dependencies.
	}
}

// Loom only creates remapJar when the target needs remapping; otherwise jar is the distributable.
val modJar = tasks.named(if (tasks.names.contains("remapJar")) "remapJar" else "jar")

val modrinthProjectId = providers.gradleProperty("modrinth_mod_id").orElse("")
val curseforgeProjectId = providers.gradleProperty("curseforge_mod_id").orElse("")
val releaseChannel = providers.gradleProperty("release_type").orElse("release")
val changelogText = providers.gradleProperty("changelog")
	.orElse(providers.environmentVariable("CHANGELOG"))
	.orElse("")
val modrinthChangelog = changelogText.map { it.ifBlank { "No changelog was specified." } }

modrinth {
	token.set(providers.environmentVariable("MODRINTH_TOKEN"))
	projectId.set(modrinthProjectId)
	versionNumber.set(project.version.toString())
	versionType.set(releaseChannel)
	changelog.set(modrinthChangelog)
	uploadFile.set(modJar)
	gameVersions.set(listOf(providers.gradleProperty("minecraft_version").get()))
	loaders.add("fabric")
	detectLoaders.set(false)
}

tasks.named("modrinth") {
	onlyIf { modrinthProjectId.get().isNotBlank() }
	notCompatibleWithConfigurationCache("Minotaur is not configuration cache compatible")
}

tasks.register<net.darkhax.curseforgegradle.TaskPublishCurseForge>("publishCurseforge") {
	group = "publishing"
	description = "Uploads the remapped mod jar to CurseForge."
	onlyIf { curseforgeProjectId.get().isNotBlank() }
	notCompatibleWithConfigurationCache("CurseForgeGradle is not configuration cache compatible")

	apiToken = providers.environmentVariable("CURSEFORGE_TOKEN").orElse("").get()
	if (curseforgeProjectId.get().isNotBlank()) {
		val artifact = upload(curseforgeProjectId.get(), modJar)
		artifact.changelog = changelogText.get()
		artifact.changelogType = "markdown"
		artifact.releaseType = releaseChannel.get()
		artifact.addEnvironment("Client", "Server")
	}
}
