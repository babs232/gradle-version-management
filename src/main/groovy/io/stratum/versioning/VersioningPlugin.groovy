package io.stratum.versioning

import org.gradle.api.Plugin
import org.gradle.api.Project
import java.util.Properties
import org.gradle.api.GradleException

class VersioningPlugin implements Plugin<Project> {

    @Override
    void apply(Project project) {
        // Version increment task
        project.tasks.register('versionIncr') {
                    doLast {
                        File propsFile = project.file('gradle.properties')
                        Properties props = new Properties()
                        props.load(propsFile.newDataInputStream())

                        def currentVersion = props.getProperty('version')
                        def parts = currentVersion.tokenize('.').collect { it as int }

                        if (parts.size() < 3) {
                            throw new GradleException('Version must follow semantic versioning: MAJOR.MINOR.PATCH')
                        }

                        def bumpType = project.findProperty('bump')
                        if (!bumpType) {
                            println "No -Pbump parameter provided. Version remains unchanged: $currentVersion"
                            project.version = currentVersion
                            return
                        }

                        switch (bumpType) {
                            case 'major':
                                parts[0]++; parts[1] = 0; parts[2] = 0; break
                            case 'minor':
                                parts[1]++; parts[2] = 0; break
                            case 'patch':
                                parts[2]++; break
                            default:
                                throw new GradleException("Unknown bump type: $bumpType. Use major|minor|patch")
                        }

                        def newVersion = parts.join('.')
                        props.setProperty('version', newVersion)
                        props.store(propsFile.newWriter(), null)

                        project.version = newVersion
                        println "Version updated: $currentVersion → $newVersion"
                    }
        }

        def commitHashProvider = project.providers.exec {
                    commandLine 'git', 'rev-parse', '--short', 'HEAD'
                }.standardOutput.getAsText().map { it.trim() }

        def branchNameProvider = project.providers.exec {
                    commandLine 'git', 'rev-parse', '--abbrev-ref', 'HEAD'
                }.standardOutput.getAsText().map { it.trim() }

        project.tasks.named('jar').configure { jar ->
            jar.enabled = true
            jar.archiveFileName = "${project.name}-base-${project.version}.jar"
            jar.manifest {
                attributes(
                    'Implementation-Title': project.name,
                    'Implementation-Version': project.version,
                    'Git-Commit': commitHashProvider.get(),
                    'Git-Branch': branchNameProvider.get()
                )
            }
        }

        project.tasks.withType(org.springframework.boot.gradle.tasks.bundling.BootJar).configureEach { bootJar ->
            bootJar.archiveFileName = "${project.name}-EXEC-${project.version}.jar"
            bootJar.manifest {
                attributes(
                    'Implementation-Title': project.name,
                    'Implementation-Version': project.version,
                    'Git-Commit': commitHashProvider.get(),
                    'Git-Branch': branchNameProvider.get()
                )
            }
        }

        project.afterEvaluate {
            // assemble depends on jar
            project.tasks.named('assemble').configure { assemble ->
                assemble.dependsOn('jar')
            }

            // assemble depends on bootJar if present
            def bootJarTask = project.tasks.findByName('bootJar')
            if (bootJarTask != null) {
                project.tasks.named('assemble').configure { assemble ->
                    assemble.dependsOn(bootJarTask)
                }
            }

            // build depends on assemble
            project.tasks.named('build').configure { build ->
                build.dependsOn('assemble')
            }
        }
    }

}
