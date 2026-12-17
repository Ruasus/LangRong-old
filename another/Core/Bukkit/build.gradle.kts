plugins {
  id("com.gradleup.shadow")
}

dependencies {
  api(project(":CoreCommon"))
  compileOnly(libs.bukkit.api)
  compileOnly(libs.placeholderapi)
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
    mergeServiceFiles()
  }
}