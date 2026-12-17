plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.velocity.api)
  compileOnly(project(":AuthAPI"))
  compileOnly(project(":CoreCommon"))
  compileOnly(project(":CoreVelocity"))
  implementation(project(":VanishCommon"))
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