// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.detekt) apply false
}

// Git hooks are never installed automatically. Run `./gradlew installGitHooks` once, by hand,
// inside a git repository to copy the hooks from scripts/git-hooks into .git/hooks.
val hooksSource = layout.projectDirectory.dir("scripts/git-hooks")
val hooksTarget = layout.projectDirectory.dir(".git/hooks")

tasks.register<Copy>("installGitHooks") {
    group = "git hooks"
    description = "Manually installs the project git hooks (pre-commit runs detekt)."
    from(hooksSource)
    into(hooksTarget)
    filePermissions { unix("rwxr-xr-x") }
    doFirst {
        if (!hooksTarget.asFile.parentFile.isDirectory) {
            throw GradleException("No .git directory found. Run `git init` (or clone the repo) first.")
        }
    }
}
