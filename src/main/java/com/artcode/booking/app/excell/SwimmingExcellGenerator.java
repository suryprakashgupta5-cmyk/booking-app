package com.artcode.booking.app.excell;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.artcode.booking.app.swimming.report.SwimmingReportResponse;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;


public class SwimmingExcellGenerator {
	
	
	
	public final List<SwimmingReportResponse>  responses ;
    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    
	public final static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");


    public SwimmingExcellGenerator(List<SwimmingReportResponse>  responses) {
        this.responses = responses;
        this.workbook = new XSSFWorkbook();
    }
    

    
    public void generateExcelFile(HttpServletResponse response) throws IOException {
        sheet = workbook.createSheet("Swimming-report");
        int rowIndex = 0;

        // Info section
        rowIndex = writeInfo(rowIndex);

        // Leave only 1 empty row (or none)
        rowIndex+=2;

        // Header
        rowIndex = writeMembersHeader(rowIndex);

        // Members
        rowIndex = writeMembers(rowIndex);

        try (ServletOutputStream outputStream = response.getOutputStream()) {
            workbook.write(outputStream);
        }
        workbook.close();
    }


    private int writeInfo(int rowIndex) {
        // Title style
        CellStyle titleStyle = workbook.createCellStyle();
        XSSFFont titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeight(14);
        titleStyle.setFont(titleFont);
        titleStyle.setAlignment(HorizontalAlignment.CENTER); // center align
        titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        // Normal style
        CellStyle valueStyle = workbook.createCellStyle();
        XSSFFont valueFont = workbook.createFont();
        valueFont.setBold(true);
        valueFont.setFontHeight(12);
        valueStyle.setFont(valueFont);
        valueStyle.setWrapText(true);

        // Row 0 → Title "Swimming Report"
        Row row0 = sheet.createRow(rowIndex++);
        createCell(row0, 0, "Swimming Report:", titleStyle);

        // Merge title across first 3 columns (Time, Lane 1, Lane 2)
        sheet.addMergedRegion(new CellRangeAddress(
                row0.getRowNum(), // first row (0)
                row0.getRowNum(), // last row (0) → same row
                0,                // first column
                2                 // last column (merge across 3 columns)
        ));

        // Row 1 → Date
        Row row1 = sheet.createRow(rowIndex++);
        createCell(row1, 0, "Date: " + dateFormatter.format(responses.get(0).getDate()), valueStyle);

        // Auto-size columns after writing
        for (int col = 0; col <= 2; col++) {
            sheet.autoSizeColumn(col);
        }

        return rowIndex; // return next row index
    }


    private int writeMembersHeader(int rowIndex) {
        CellStyle headerStyle = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeight(12);
        headerStyle.setFont(font);

        Row row = sheet.createRow(rowIndex++);
        createCell(row, 0, "Time", headerStyle);
        createCell(row, 1, "Lane 1", headerStyle);
        createCell(row, 2, "Lane 2", headerStyle);

        return rowIndex;
    }


    
    private int writeMembers(int startRow) {
        CellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setFontHeight(12);
        style.setFont(font);
        style.setWrapText(true);

        for (SwimmingReportResponse response : responses) {
            List<String> lane1 = response.getLane1();
            List<String> lane2 = response.getLane2();
            if ((lane1 == null || lane1.isEmpty()) && (lane2 == null || lane2.isEmpty())) {
                continue;
            }

            int maxRows = Math.max(lane1.size(), lane2.size());

            for (int i = 0; i < maxRows; i++) {
                Row row = sheet.createRow(startRow++);

                // Column 0 → Time (only in first row for that response)
                if (i == 0) {
                    createCell(row, 0, response.getTime(), style);
                }

                if (i < lane1.size()) {
                    createCell(row, 1, lane1.get(i), style);
                }

                if (i < lane2.size()) {
                    createCell(row, 2, lane2.get(i), style);
                }
            }

            // Leave 1 empty row between responses
            startRow++;
        }

        // Auto-size AFTER everything
        for (int col = 0; col <= 2; col++) {
            sheet.autoSizeColumn(col);
        }

        return startRow;  //  return updated index
    }



    private void createCell(Row row, int columnCount, Object valueOfCell, CellStyle style) {
        Cell cell = row.createCell(columnCount);
        if (valueOfCell instanceof Integer) {
            cell.setCellValue((Integer) valueOfCell);
        } else if (valueOfCell instanceof Long) {
            cell.setCellValue((Long) valueOfCell);
        } else if (valueOfCell instanceof String) {
            cell.setCellValue((String) valueOfCell);
        } else if (valueOfCell instanceof Double) {
            cell.setCellValue((Double) valueOfCell);
        }
        if (style != null) {
            cell.setCellStyle(style);
        }
    }
    
    
    
    

}
