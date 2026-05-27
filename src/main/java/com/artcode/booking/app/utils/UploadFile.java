/**
 * 
 */
package com.artcode.booking.app.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author VISION
 *
 */
@Component
public class UploadFile {
	
	
	
	@Autowired
	private Environment env;

	private static String FILE;
	
	private static String UPLOAD_FOLDER;

	public String uploadFile(MultipartFile file, String folder) throws IOException {
        UPLOAD_FOLDER = env.getProperty("upload-path");
        
        if (UPLOAD_FOLDER == null || UPLOAD_FOLDER.isEmpty()) {
            throw new IOException("Upload path is not set in properties file.");
        }
 
        String directoryPath = UPLOAD_FOLDER + File.separator + folder;
        
        boolean status = createFolder(directoryPath);
        
        byte[] bytes = file.getBytes();
 
        String fileNameWithoutExt = FilenameUtils.removeExtension(file.getOriginalFilename().replaceAll("\\s", ""));
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS")) + "." + extension;
        String finalFileName = fileNameWithoutExt + "_" + timestamp;
 
        Path filePath = Paths.get(directoryPath, finalFileName);
        Files.write(filePath, bytes);
 
       // log.info(status + " File path: " + filePath.toString() + " absolute path: " + filePath.toAbsolutePath());
 
        String accessUrl = env.getProperty("access.file.url");
        return accessUrl + folder + "/" + finalFileName;
    }
	
	public FileSystemResource downloadFile(String path) throws IOException {
		File file = new File(path);
		FileSystemResource resource =  new FileSystemResource(file);
//		byte[] byteArr = IOUtils.toByteArray(resource.getInputStream());
		return resource;
	}
	

	
	private boolean createFolder(String directoryPath) {
        try {
            Files.createDirectories(Paths.get(directoryPath));
            return true;
        } catch (IOException e) {
            System.err.println("Failed to create directory: " + directoryPath);
            e.printStackTrace();
            return false;
        }
    }
	
	
}
