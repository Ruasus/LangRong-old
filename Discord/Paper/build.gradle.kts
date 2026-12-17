plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.paper.api)
  compileOnly(project(":CoreCommon"))
  compileOnly(project(":CorePaper"))
  implementation(project(":DiscordCommon"))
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