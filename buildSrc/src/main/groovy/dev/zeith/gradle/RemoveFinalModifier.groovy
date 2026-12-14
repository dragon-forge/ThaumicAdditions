package dev.zeith.gradle

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.*
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes

import java.util.stream.Collectors
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

abstract class RemoveFinalModifier extends DefaultTask {
    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    abstract RegularFileProperty getInputJar()

    @OutputFile
    abstract RegularFileProperty getOutputJar()

    @Input
    abstract ListProperty<String> getTargetClasses()

    @TaskAction
    void patch() {
        File input = inputJar.get().asFile
        File output = outputJar.get().asFile

        Set<String> targets = targetClasses.get().stream().map { it.replace('.', '/') + ".class" }.collect(Collectors.toSet())

        output.parentFile.mkdirs()

        int found = 0
        boolean modified = false

        ZipFile zip = new ZipFile(input)

        try {
            ZipOutputStream out = new ZipOutputStream(
                    new FileOutputStream(output)
            )

            try {
                zip.entries().each { entry ->
                    String name = entry.name

                    ZipEntry newEntry = new ZipEntry(name)

                    if (entry.time >= 0)
                        newEntry.time = entry.time

                    if (entry.comment != null)
                        newEntry.comment = entry.comment

                    out.putNextEntry(newEntry)

                    if (targets.contains(name)) {
                        found++

                        zip.getInputStream(entry).withCloseable { stream ->
                            ClassReader reader = new ClassReader(stream)
                            ClassWriter writer = new ClassWriter(0)

                            reader.accept(
                                    new ClassVisitor(Opcodes.ASM9, writer)
                                    {
                                        @Override
                                        void visit(
                                                int version,
                                                int access,
                                                String cname,
                                                String signature,
                                                String superName,
                                                String[] interfaces
                                        ) {
                                            if ((access & Opcodes.ACC_FINAL) != 0)
                                                modified = true

                                            access &= ~Opcodes.ACC_FINAL

                                            super.visit(
                                                    version,
                                                    access,
                                                    cname,
                                                    signature,
                                                    superName,
                                                    interfaces
                                            )
                                        }
                                    },
                                    0
                            )

                            out.write(writer.toByteArray())
                        }
                    } else {
                        zip.getInputStream(entry).withCloseable {
                            it.transferTo(out)
                        }
                    }

                    out.closeEntry()
                }
            }
            finally {
                out.close()
            }
        }
        finally {
            zip.close()
        }

        if (found < targets.size()) {
            output.delete()

            throw new GradleException(
                    "Could not find ${targets} in ${input.name}"
            )
        }

        logger.lifecycle(
                modified
                        ? "Removed ACC_FINAL from ${targets} in ${input.name}"
                        : "${targets} was already non-final in ${input.name}"
        )
    }
}
