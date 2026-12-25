import org.jetbrains.gradle.ext.Application
import org.jetbrains.gradle.ext.ProjectSettings
import org.jetbrains.gradle.ext.RunConfigurationContainer

plugins {
    id("com.gtnewhorizons.gtnhconvention")
}

minecraft {
    extraRunJvmArguments.add("-Dfml.coreMods.load=com.stevekung.squidnoglitch.SquidNoGlitchPlugin")
}

// The "(IJ Native)" run configs default to the IDEA project SDK, but LaunchWrapper only works on Java 8.
val java8Home = javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(8) }
    .map { it.metadata.installationPath.asFile.absolutePath }

val ideaSettings = (idea.project as ExtensionAware).extensions.getByType<ProjectSettings>()
(ideaSettings as ExtensionAware).extensions.getByType<RunConfigurationContainer>()
    .withType<Application>()
    .configureEach { alternativeJrePath = java8Home.get() }
