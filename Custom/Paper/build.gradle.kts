plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.paper.api)
  compileOnly(project(":AuthAPI"))
  compileOnly(project(":CoreCommon"))
  compileOnly(project(":CorePaper"))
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