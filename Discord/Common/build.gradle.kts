dependencies {
  api(project(":DiscordAPI"))
  compileOnly(project(":CoreCommon"))
  implementation(libs.jda)
}