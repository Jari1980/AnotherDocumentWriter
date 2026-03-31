package com.jari.documentwriter.service;

import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

@Service
public class TemplateProcessor {

    public void fillTemplate(String templatePath, String outputPath, Map<String, String> data) throws IOException {
        //Create a temporary directory where ODT file is extracted
        Path tempDir = Files.createTempDirectory("odt-temp");

        //Unzip
        unzip(templatePath, tempDir.toString());

        //Read content.xml
        Path contentPath = tempDir.resolve("content.xml");
        String contentXml = Files.readString(contentPath, StandardCharsets.UTF_8);

        //Replace placeholders (like {{name}} with actual values
        for(String key : data.keySet()){
            contentXml = contentXml.replace("{{" + key + "}}", data.get(key));
        }

        //Write back
        Files.writeString(contentPath, contentXml, StandardCharsets.UTF_8);

        //Zip
        zip(tempDir.toString(), outputPath);
    }

    //Unzip a .odt file into a directory
    private void unzip(String zipFile, String destDir) throws IOException{
        try(ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))){
            ZipEntry entry;

            //Iterate through all files inside the ZIP archive
            while((entry = zis.getNextEntry()) != null){
                File newFile = new File(destDir, entry.getName());
                // If entry is a directory, directory is created
                if(entry.isDirectory()){
                    newFile.mkdirs();
                    continue;
                }
                //Ensure parent directories exist
                new File(newFile.getParent()).mkdirs();

                //Copy file content from ZIP to disk
                try(FileOutputStream fos = new FileOutputStream(newFile)){
                    zis.transferTo(fos);
                }
            }
        }
    }

    //Zip a directory back into an ODT file
    private void zip(String sourceDir, String zipFile) throws IOException{
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            Path sourcePath = Paths.get(sourceDir);

            //Walk through all files in the directory
            Files.walk(sourcePath).forEach(path -> {
                try {
                    //Get relative path inside ZIP
                    String zipEntryName = sourcePath.relativize(path).toString();

                    //Skip directories
                    if (Files.isDirectory(path)) return;

                    //Create new ZIP entry
                    zos.putNextEntry(new ZipEntry(zipEntryName));

                    //Copy file content into ZIP
                    Files.copy(path, zos);

                    //Close current entry
                    zos.closeEntry();

                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        }
    }
}
