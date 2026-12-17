plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.log4j.core)
  compileOnly(libs.paper.api)
  compileOnly(project(":CoreCommon"))
  compileOnly(project(":CorePaper"))
  implementation(libs.bcrypt)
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