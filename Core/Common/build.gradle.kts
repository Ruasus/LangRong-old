dependencies {
  api(libs.caffeine)
  api(project(":CoreAPI"))
  compileOnly(libs.adventure.minimessage)
  compileOnly(libs.luckperms.api)
  compileOnly(libs.gson)
  implementation(libs.hikari)
  implementation(libs.mariadb)
}