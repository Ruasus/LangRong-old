  plugins {
    id("com.gradleup.shadow") version "9.6.1" apply false
  }

  allprojects {
    group = "ruasus.langrong"
    version = "1.0.0"
    val paper_version by extra(26.3)

    repositories {
      mavenCentral()
      maven("https://oss.sonatype.org/content/repositories/snapshots")
      maven("https://repo.codemc.org/repository/maven-public/")
      maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
      maven("https://repo.papermc.io/repository/maven-public")
    }
  }

subprojects {
  apply(plugin = "java-library")
  val pluginName: String = "LR" + projectDir.parentFile.name
  extensions.configure<BasePluginExtension> {
    archivesName.set(pluginName + projectDir.name)
  }
  val main = "me.ruasus.lr" + projectDir.parentFile.name.lowercase() + "." + projectDir.name.lowercase() + ".Main"
  val proVersion = version
  val paperVer = project.extra["paper_version"]!!
  val metaFiles = listOf("plugin.yml", "velocity-plugin.json")
  val metaDir = layout.buildDirectory.dir("generated/meta")
  val resDir = layout.buildDirectory.dir("resources/main")

  val expandMeta = tasks.register<Copy>("expandMeta") {
    from(layout.projectDirectory.dir("src/main/resources")) {
      include(metaFiles)
    }
    into(metaDir)
    expand(
      "id" to pluginName.lowercase(),
      "main" to main,
      "name" to pluginName,
      "paper_version" to paperVer,
      "version" to proVersion,
    )
  }

  tasks.withType<AbstractArchiveTask>().configureEach {
    dependsOn(expandMeta)
    from(metaDir)
    eachFile {
      val raw = file.toPath().startsWith(resDir.get().asFile.toPath())
      if (raw && name in metaFiles)
        exclude()
    }
  }

  tasks.withType<JavaCompile> {
    options.release.set(25)
    options.compilerArgs.addAll(listOf("-Xlint:deprecation", "-Xlint:unchecked"))
    options.encoding = "UTF-8"
  }
}