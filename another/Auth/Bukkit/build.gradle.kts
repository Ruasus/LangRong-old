plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.log4j.core)
  compileOnly(libs.bukkit.api)
  compileOnly(project(":CoreCommon"))
  compileOnly(project(":CoreBukkit"))
  implementation(project(":AuthCommon"))
}

tasks {
  build {
    dependsOn(shadowJar)
  }

  jar {
    enabled = false
  }

  shadowJar {
    archiveClassifier.set("")
  }
}