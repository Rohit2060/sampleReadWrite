package org.rohit.samplecode;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class providing simple API calls to read and write Excel files (XLSX) on local disk.
 * Uses Apache POI (poi-ooxml).
 */
public class ExcelUtil {

    /**
     * Writes the provided 2D string data to an Excel file (overwrites if exists).
     * Each inner list represents a row; each string is written to a cell as text.
     *
     * @param filePath  path to the .xlsx file to create/overwrite
     * @param sheetName sheet name to write into
     * @param data      2D list of strings representing rows and cells
     * @throws IOException on IO errors
     */
    public static void writeData(String filePath, String sheetName, List<List<String>> data) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName == null ? "Sheet1" : sheetName);

            for (int r = 0; r < data.size(); r++) {
                Row row = sheet.createRow(r);
                List<String> rowData = data.get(r);
                for (int c = 0; c < rowData.size(); c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(rowData.get(c));
                }
            }

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        }
    }

    /**
     * Reads data from the given file and sheet. Returns a list of rows, each row is a list of cell text.
     * If the file or sheet doesn't exist, returns an empty list.
     *
     * @param filePath  path to the .xlsx file
     * @param sheetName sheet to read (if null, first sheet is used)
     * @return 2D list of cell text
     * @throws IOException on IO errors
     */
    public static List<List<String>> readData(String filePath, String sheetName) throws IOException {
        File f = new File(filePath);
        List<List<String>> result = new ArrayList<>();
        if (!f.exists()) {
            return result;
        }

        try (FileInputStream fis = new FileInputStream(f); Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = (sheetName == null) ? workbook.getSheetAt(0) : workbook.getSheet(sheetName);
            if (sheet == null) return result;

            int lastRow = sheet.getLastRowNum();
            for (int r = sheet.getFirstRowNum(); r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    result.add(new ArrayList<>());
                    continue;
                }
                List<String> rowData = new ArrayList<>();
                int lastCell = row.getLastCellNum();
                if (lastCell < 0) lastCell = 0;
                for (int c = 0; c < lastCell; c++) {
                    Cell cell = row.getCell(c);
                    rowData.add(getCellStringValue(cell));
                }
                result.add(rowData);
            }
        }
        return result;
    }

    /**
     * Appends a single row to the specified sheet. If file or sheet doesn't exist, they are created.
     *
     * @param filePath  path to the .xlsx file
     * @param sheetName sheet name to append into
     * @param rowData   list of cell values for the row
     * @throws IOException on IO errors
     */
    public static void appendRow(String filePath, String sheetName, List<String> rowData) throws IOException {
        File f = new File(filePath);
        Workbook workbook = null;
        boolean existing = f.exists();
        if (existing) {
            try (FileInputStream fis = new FileInputStream(f)) {
                workbook = new XSSFWorkbook(fis);
                // must write later
            }
        }

        if (workbook == null) {
            workbook = new XSSFWorkbook();
        }

        try {
            Sheet sheet = (sheetName == null) ? workbook.getSheetAt(0) : workbook.getSheet(sheetName);
            if (sheet == null) {
                sheet = workbook.createSheet(sheetName == null ? "Sheet1" : sheetName);
            }

            int newRowNum = sheet.getLastRowNum();
            // If sheet is empty, getLastRowNum() returns 0 but there might be no rows, so check first row
            if (sheet.getPhysicalNumberOfRows() == 0) {
                newRowNum = 0;
            } else {
                newRowNum = sheet.getLastRowNum() + 1;
            }

            Row row = sheet.createRow(newRowNum);
            for (int c = 0; c < rowData.size(); c++) {
                Cell cell = row.createCell(c);
                cell.setCellValue(rowData.get(c));
            }

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        } finally {
            if (workbook != null) {
                workbook.close();
            }
        }
    }

    private static String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case BOOLEAN:
                return Boolean.toString(cell.getBooleanCellValue());
            case NUMERIC:
                // remove .0 if integer
                double d = cell.getNumericCellValue();
                if (d == (long) d) {
                    return Long.toString((long) d);
                }
                return Double.toString(d);
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return Double.toString(cell.getNumericCellValue());
                }
            case BLANK:
                return "";
            default:
                return cell.toString();
        }
    }
}

