plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.velocity.api)
  compileOnly(project(":CoreCommon"))
  compileOnly(project(":CoreVelocity"))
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
    mergeServiceFiles()
  }
}