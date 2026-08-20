package com.docker.Docker_demo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/names")
public class NameController {
    @Value("${app.file.path}")
private String filepath;
    @PostMapping
    public String addName(@RequestBody String name) throws IOException
    {
        File file = new File(filepath);
       File parentDir = file.getParentFile();
       if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
           throw new IOException("Could not create parent directory");
       }
       try(FileWriter fw = new FileWriter(file,true))
       {
           fw.write(name + System.lineSeparator());
       }
       return "Name saved Successfully";
    }
    @GetMapping
    public List<String> getNames() throws IOException {

        File file = new File(filepath);

        if (!file.exists()) {
            return List.of();
        }

        return Files.readAllLines(file.toPath());
    }
    @PutMapping("/{oldName}")
    public String updateName(@PathVariable("oldName") String oldName, @RequestBody String name) throws IOException {
        File file = new File(filepath);

        if (!file.exists()) {
            return "File does not exist";
        }

        List<String> names = Files.readAllLines(file.toPath());
        List<String> updatedNames = new ArrayList<>();
        boolean updated = false;

        for (String currentName : names) {
            if (currentName.trim().equalsIgnoreCase(oldName.trim())) {
                updatedNames.add(name.trim());
                updated = true;
            } else {
                updatedNames.add(currentName);
            }
        }

        if (!updated) {
            return "Name not found";
        }

        writeNames(updatedNames);
        return "Name updated successfully";
    }

    @DeleteMapping("/{names}")
    public String deleteNames(@PathVariable("names") String name) {
        if (name == null || name.isBlank()) {
            return "Name is required";
        }

        File file = new File(filepath);

        if (!file.exists()) {
            return "File does not exist";
        }

        if (file.delete()) {
            return "Names deleted successfully";
        }

        return "Failed to delete names";
    }

    private void writeNames(List<String> names) throws IOException {
        File file = new File(filepath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw new IOException("Could not create parent directory");
        }

        try (FileWriter fw = new FileWriter(file, false)) {
            for (String name : names) {
                fw.write(name + System.lineSeparator());
            }
        }
    }

}
