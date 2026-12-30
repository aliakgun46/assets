pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral() } }
rootProject.name = "nobet-oyunlari"
include(":motor", ":veri", ":arayuz", ":ambulans", ":santiye", ":isg")
