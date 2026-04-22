package com.apoorv.ExcelToSql.Controller;

import com.apoorv.ExcelToSql.Service.ExcelUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/closeout")
public class UploadController {

    @Autowired
    private ExcelUploadService excelUploadService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadExcel(@RequestParam("file") MultipartFile file ){
        if(file.isEmpty()){
            return ResponseEntity.badRequest().body("Pleasde select a file to upload");
        }

        try{
            String summary=excelUploadService.processAndSave(file);
            return ResponseEntity.ok(summary);
        }
        catch (Exception e){
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }
}
