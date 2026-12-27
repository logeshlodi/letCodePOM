package io.github.logeshlodi.letcode.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Reads a test-data workbook into the {@code Object[][]} shape a TestNG {@code @DataProvider} returns.
 *
 * <p>Changes from the original version, and why:
 * <ul>
 *   <li>The workbook is read from the classpath ({@code src/test/resources/testdata}) instead of
 *       {@code ./data/}, so it works whatever folder the tests are started from, on any OS.</li>
 *   <li>try-with-resources closes the workbook even when reading fails. The old code could leave
 *       it open, and carried on with a {@code null} workbook after an error.</li>
 *   <li>Blank rows are skipped instead of causing a NullPointerException.</li>
 *   <li>{@link DataFormatter} returns each cell as the text Excel shows, so a phone number stays
 *       "9876543210" instead of becoming "9.87654321E9".</li>
 * </ul>
 */
public final class ExcelDataReader {

    private static final String FOLDER = "testdata/";

    private ExcelDataReader() {
    }

    /**
     * Every row after the header of the first sheet, as text.
     *
     * @param fileName workbook name without ".xlsx", for example "login-data"
     */
    public static Object[][] getExcelData(String fileName) {
        String resource = FOLDER + fileName + ".xlsx";
        try (InputStream in = ExcelDataReader.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalArgumentException("Test data not found on the classpath: " + resource);
            }
            try (Workbook workbook = WorkbookFactory.create(in)) {
                return read(workbook.getSheetAt(0));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + resource, e);
        }
    }

    private static Object[][] read(Sheet sheet) {
        DataFormatter formatter = new DataFormatter();
        int columns = sheet.getRow(0).getLastCellNum();
        return java.util.stream.IntStream.rangeClosed(1, sheet.getLastRowNum())
                .mapToObj(sheet::getRow)
                .filter(row -> row != null && !isBlank(row, formatter))
                .map(row -> {
                    Object[] values = new Object[columns];
                    for (int column = 0; column < columns; column++) {
                        values[column] = formatter.formatCellValue(row.getCell(column));
                    }
                    return values;
                })
                .toArray(Object[][]::new);
    }

    private static boolean isBlank(Row row, DataFormatter formatter) {
        for (int column = 0; column < row.getLastCellNum(); column++) {
            if (!formatter.formatCellValue(row.getCell(column)).isBlank()) {
                return false;
            }
        }
        return true;
    }
}
