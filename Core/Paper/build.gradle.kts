plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.paper.api)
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