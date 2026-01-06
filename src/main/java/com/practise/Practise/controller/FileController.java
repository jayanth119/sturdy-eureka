package com.practise.Practise.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;

@CrossOrigin
@RestController
@RequestMapping("/v1/api/file")
public class FileController {

@RequestMapping("/upload")
public ResponseEntity<String> upload( @RequestParam("file") MultipartFile file){

    String filePath = System.getProperty("user.dir") + "/Uploads" + File.separator + file.getOriginalFilename();
    String fileUploadStatus;

    // Try block to check exceptions
    try {

        // Creating an object of FileOutputStream class
        FileOutputStream fout = new FileOutputStream(filePath);
        fout.write(file.getBytes());

        // Closing the connection
        fout.close();
        fileUploadStatus = "File Uploaded Successfully";

    }

    // Catch block to handle exceptions
    catch (Exception e) {
        e.printStackTrace();
        fileUploadStatus =  "Error in uploading file: " + e;
    }
    return new ResponseEntity<>(fileUploadStatus, HttpStatus.OK);


}


    @RequestMapping(value = "/getFiles", method = RequestMethod.GET)
    public String[] getFiles()
    {
        String folderPath = System.getProperty("user.dir") +"/Uploads";

        // Creating a new File instance
        File directory= new File(folderPath);

        // list() method returns an array of strings
        // naming the files and directories
        // in the directory denoted by this abstract pathname
        String[] filenames = directory.list();

        // returning the list of filenames
        return filenames;

    }



}
