package com.apoorv.ExcelToSql.Service;

import com.apoorv.ExcelToSql.Model.AvbCloseout;
import com.apoorv.ExcelToSql.Repository.AvbCloseoutRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelUploadService {


    @Autowired
    private AvbCloseoutRepository avbCloseoutRepository;

    public String processAndSave(MultipartFile file) throws IOException{
        List<AvbCloseout> dataList= new ArrayList<>();
        List<Integer> skippedRows= new ArrayList<>();
        int successCount=0;

        try(Workbook workbook = new XSSFWorkbook(file.getInputStream())){
            Sheet sheet= workbook.getSheetAt(0);
            for(Row row: sheet){
                //skip for header row
                if(row.getRowNum()==0){
                    continue;
                }

            try{
                String sku= getCleanString(row.getCell(0));
                String closeoutId= getCleanString(row.getCell(3));
                String linqIdRaw= getCleanString(row.getCell(2));

                if(sku.isEmpty() || closeoutId.isEmpty()|| linqIdRaw.isEmpty()){
                    skippedRows.add(row.getRowNum()+1);
                    continue;
                }

                Integer linqId= Integer.parseInt(linqIdRaw.replace(",",""));

                AvbCloseout entry = avbCloseoutRepository.findById(sku).orElse(new AvbCloseout());
                entry.setAvbSku(sku);
                entry.setAvbBrand(getCleanString(row.getCell(1)));
                entry.setLinqId(linqId);
                entry.setCloseoutId(closeoutId);
                entry.setCloseoutType(getCleanString(row.getCell(4)));
                //Default
                entry.setAvbStatus("ACTIVE");
                avbCloseoutRepository.save(entry);
                successCount++;
            }
            catch (Exception e){
                // Log error for specific row and continue
                skippedRows.add(row.getRowNum() + 1);
            }
            }
        }
        String result = "Processed " + successCount + " records.";
        if (!skippedRows.isEmpty()) {
            result += " Skipped rows: " + skippedRows.toString();
        }
        return result;
    }
    private String getCleanString(Cell cell) {
        if (cell == null) return "";
        String value;
        if (cell.getCellType() == CellType.NUMERIC) {
            // Convert numeric to string to handle commas later
            value = String.valueOf((long) cell.getNumericCellValue());
        } else {
            value = cell.getStringCellValue();
        }
        return (value == null) ? "" : value.trim();
    }
    // Helper to handle both String and Numeric cells gracefully
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: return String.valueOf((int)cell.getNumericCellValue());
            default: return "";
        }
    }
}
