plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.velocity.api)
  compileOnly(project(":AuthAPI"))
  compileOnly(project(":CoreCommon"))
  compileOnly(project(":CoreVelocity"))
  compileOnly(project(":VanishAPI"))
  implementation(project(":CustomCommon"))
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