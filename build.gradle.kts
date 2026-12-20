// Root build: the single place where the project version lives.
//
// Every module (api, common, bukkit, fabric) inherits `group` and `version` from
// here, so bumping the version once updates every jar name, plugin.yml and
// fabric.mod.json in the build.

allprojects {
    group = "lol.vedant"
    version = "1.2.0"
}

tasks.register("publishMods") {
    group = "publishing"
    description = "Uploads the Bukkit plugin and the Fabric mod to Modrinth and CurseForge."
    dependsOn(
        ":waypoint-bukkit:modrinth",
        ":waypoint-bukkit:publishCurseforge",
        ":waypoint-fabric:modrinth",
        ":waypoint-fabric:publishCurseforge",
    )
}
