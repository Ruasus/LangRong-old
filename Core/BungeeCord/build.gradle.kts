plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.bungee.api)
  implementation(libs.adventure.minimessage)
  implementation(project(":CoreCommon"))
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