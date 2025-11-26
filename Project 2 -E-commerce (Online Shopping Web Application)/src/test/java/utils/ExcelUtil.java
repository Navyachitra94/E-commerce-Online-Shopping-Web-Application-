package utils;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ExcelUtil implements AutoCloseable {
    private XSSFWorkbook workbook;
    private XSSFSheet sheet;

    /**
     * Constructor tries:
     * 1) ${user.dir}/Datafiles/test-data/{filename}
     * 2) classpath resource (src/test/resources/Datafiles/test-data/{filename})
     *
     * Pass relativePathOrFilename as just the file name, e.g. "demoblaze_testdata.xlsx"
     */
    public ExcelUtil(String relativePathOrFilename, String sheetName) {
        try {
            // 1) Try resolving relative to project working dir (matches your project screenshot)
            Path byUserDir = Paths.get(System.getProperty("user.dir"), "Datafiles", "test-data", relativePathOrFilename);
            InputStream is = null;

            if (Files.exists(byUserDir)) {
                is = Files.newInputStream(byUserDir);
            } else {
                // 2) Try classpath (useful when test-data is under src/test/resources/Datafiles/test-data/)
                is = Thread.currentThread().getContextClassLoader()
                        .getResourceAsStream("Datafiles/test-data/" + relativePathOrFilename);
            }

            if (is == null) {
                // Helpful runtime message
                throw new RuntimeException("Excel file not found. Looked for:\n" +
                        " 1) " + byUserDir.toAbsolutePath() + "\n" +
                        " 2) classpath:/Datafiles/test-data/" + relativePathOrFilename + "\n" +
                        "Please ensure the file exists in one of these locations.");
            }

            workbook = new XSSFWorkbook(is);
            sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                workbook.close();
                throw new RuntimeException("Sheet '" + sheetName + "' not found in Excel file.");
            }
            is.close();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load Excel file: " + e.getMessage(), e);
        }
    }

    public Object[][] getSheetDataAsObjectArray() {
        int rowCount = sheet.getPhysicalNumberOfRows();
        int colCount = sheet.getRow(0).getLastCellNum();
        Object[][] data = new Object[rowCount - 1][colCount];
        DataFormatter formatter = new DataFormatter();

        for (int i = 1; i < rowCount; i++) {
            for (int j = 0; j < colCount; j++) {
                if (sheet.getRow(i).getCell(j) != null) {
                    data[i - 1][j] = formatter.formatCellValue(sheet.getRow(i).getCell(j));
                } else {
                    data[i - 1][j] = "";
                }
            }
        }
        return data;
    }

    @Override
    public void close() {
        try {
            if (workbook != null) workbook.close();
        } catch (IOException ignored) {}
    }
}
