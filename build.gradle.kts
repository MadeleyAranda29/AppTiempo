// Top-level build file where you can add configuration options common to all sub-projects/modules.
// Reemplazo de alias por ids con versiones explícitas para evitar "Unresolved reference 'libs'/'alias'" en el IDE
plugins {
    id("com.android.application") version "8.12.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}