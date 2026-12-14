
package dev.zeith.gradle

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

abstract class GithubSourcesJar extends DefaultTask
{
    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    abstract RegularFileProperty getInputZip()

    @OutputFile
    abstract RegularFileProperty getOutputJar()

    @TaskAction
    void buildSourcesJar()
    {
        File input = inputZip.get().asFile
        File output = outputJar.get().asFile

        output.parentFile.mkdirs()

        int sourceCount = 0
        Set<String> writtenEntries = new HashSet<>()

        ZipFile zip = new ZipFile(input)

        try
        {
            ZipOutputStream out = new ZipOutputStream(
                    new FileOutputStream(output)
            )

            try
            {
                zip.entries().each { entry ->
                    if(entry.directory)
                        return

                    String name = entry.name.replace('\\', '/')

                    // Locate the actual Java source root, ignoring GitHub's
                    // automatically generated archive root directory.
                    int sourceRoot = name.indexOf('/src/main/java/')

                    if(sourceRoot >= 0)
                        name = name.substring(sourceRoot + '/src/main/java/'.length())
                    else if(name.startsWith('src/main/java/'))
                        name = name.substring('src/main/java/'.length())
                    else
                        return

                    // Ignore everything except Java source files.
                    if(!name.endsWith('.java') || name.isEmpty())
                        return

                    // Avoid duplicate entries.
                    if(!writtenEntries.add(name))
                        return

                    ZipEntry outputEntry = new ZipEntry(name)

                    if(entry.time >= 0)
                        outputEntry.time = entry.time

                    out.putNextEntry(outputEntry)

                    zip.getInputStream(entry).withCloseable {
                        it.transferTo(out)
                    }

                    out.closeEntry()
                    sourceCount++
                }
            }
            finally
            {
                out.close()
            }
        }
        finally
        {
            zip.close()
        }

        if(sourceCount == 0)
        {
            output.delete()

            throw new GradleException(
                    "No Java sources found in ${input.name}. " +
                            "Expected files under src/main/java/."
            )
        }

        logger.lifecycle(
                "Created ${output.name} containing ${sourceCount} Java source files"
        )
    }
}