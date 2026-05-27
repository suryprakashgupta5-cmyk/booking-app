package com.artcode.booking.app.excell;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class InvoiceExcellGenerator {

    private final ActivityReportExcellResponse activityReportExcellResponse;
    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    
	public final static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");


    public InvoiceExcellGenerator(ActivityReportExcellResponse activityReportExcellResponse) {
        this.activityReportExcellResponse = activityReportExcellResponse;
        this.workbook = new XSSFWorkbook();
    }

    public void generateExcelFile(HttpServletResponse response) throws IOException {
        sheet = workbook.createSheet("Activity-report"); // single sheet
        int rowIndex = 0;

        // Write activity info + totals
        rowIndex = writeInfo(rowIndex);

        // Leave 2 empty rows
        rowIndex += 2;

        // Write Booked/Waiting members header
        rowIndex = writeMembersHeader(rowIndex);

        // Write member lists
        writeMembers(rowIndex);

        // Write to HTTP response
        try (ServletOutputStream outputStream = response.getOutputStream()) {
            workbook.write(outputStream);
        }
        workbook.close();
    }

    private int writeInfo(int rowIndex) {
        CellStyle headerStyle = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeight(12);
        headerStyle.setFont(font);
        headerStyle.setWrapText(true);

        
        CellStyle headerStyleValue = workbook.createCellStyle();

        XSSFFont fontValue = workbook.createFont();
        fontValue.setBold(false);
        fontValue.setFontHeight(12);
        headerStyleValue.setFont(fontValue);
        headerStyleValue.setWrapText(true);
        
        for (int col = 0; col <= 6; col++) {
            sheet.autoSizeColumn(col); // adjust width automatically
        }


        // Row 0 → Activity Name + Location Name
        Row row0 = sheet.createRow(rowIndex++);
        createCell(row0, 0, "Activity Name:", headerStyle);
        createCell(row0, 1, activityReportExcellResponse.getActivityName(), headerStyleValue);
        createCell(row0, 5, "Location Name:", headerStyle);
        createCell(row0, 6, activityReportExcellResponse.getLocationName(), headerStyleValue);

        // Row 1 → Date + Status
        Row row1 = sheet.createRow(rowIndex++);
        createCell(row1, 0, "Date:", headerStyle);dateFormatter.format(activityReportExcellResponse.getDate());
        createCell(row1, 1, dateFormatter.format(activityReportExcellResponse.getDate()).toString(), headerStyleValue);
        createCell(row1, 5, "Status:", headerStyle);
        createCell(row1, 6, activityReportExcellResponse.getStatus(), headerStyleValue);

        // Row 2 → Start Time + End Time
        Row row2 = sheet.createRow(rowIndex++);
        createCell(row2, 0, "Start Time:", headerStyle);
        createCell(row2, 1, activityReportExcellResponse.getStartTime(), headerStyleValue);
        createCell(row2, 5, "End Time:", headerStyle);
        createCell(row2, 6, activityReportExcellResponse.getEndTime(), headerStyleValue);

        // Row 3 → Total Booked Members + Total Waiting Members
        Row row3 = sheet.createRow(rowIndex++);
        createCell(row3, 0, "Total Booked Members:", headerStyle);
        createCell(row3, 1, activityReportExcellResponse.getBookedMember(), headerStyleValue);
        createCell(row3, 5, "Total Waiting Members:", headerStyle);
        createCell(row3, 6, activityReportExcellResponse.getWaitingMember(), headerStyleValue);

        return rowIndex; // return current row index
    }

    private int writeMembersHeader(int rowIndex) {
        CellStyle headerStyle = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeight(12);
        headerStyle.setFont(font);

        Row row = sheet.createRow(rowIndex++);
        createCell(row, 0, "Booked Members", headerStyle);
        createCell(row, 2, "Waiting Members", headerStyle);

        return rowIndex;
    }

    private void writeMembers(int startRow) {
        CellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setFontHeight(12);
        style.setFont(font);
        style.setWrapText(true);
        
        for (int col = 0; col <= 6; col++) {
            sheet.autoSizeColumn(col); // adjust width automatically
        }

        List<String> bookedMembers = activityReportExcellResponse.getBookedMemberList();
        List<String> waitingMembers = activityReportExcellResponse.getWaitingMemberList();

        int maxRows = Math.max(bookedMembers.size(), waitingMembers.size());

        for (int i = 0; i < maxRows; i++) {
            Row row = sheet.createRow(startRow + i);

            if (i < bookedMembers.size()) {
                createCell(row, 0, bookedMembers.get(i), style);
            }
            if (i < waitingMembers.size()) {
                createCell(row, 2, waitingMembers.get(i), style);
            }
        }

        // Auto-size columns
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(2);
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
