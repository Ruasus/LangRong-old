plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.skinsrestorer.api)
  compileOnly(libs.velocity.api)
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
    mergeServiceFiles()
  }
}