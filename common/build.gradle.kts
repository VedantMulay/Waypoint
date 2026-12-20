plugins {
    id("java")
    id("buildlogic.java-conventions")


}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    api(libs.com.zaxxer.hikaricp)
    api(libs.org.xerial.sqlite.jdbc)

}

tasks.test {
    useJUnitPlatform()
}