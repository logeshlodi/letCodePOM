package io.github.logeshlodi.letcode.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Reads cells from a workbook and writes results back, for example PASS or FAIL per row.
 *
 * <p>Changes from the original version, and why:
 * <ul>
 *   <li>The fields are instance fields, not {@code static}: with static fields two tests running
 *       in parallel would read each other's workbook.</li>
 *   <li>It is {@link AutoCloseable}, so {@code try (ExcelUtils excel = ...)} always closes the file.</li>
 *   <li>Results are written to a copy under {@code target/}, never into the source workbook.
 *       Writing into a committed file changed it on every run, so git always showed it as modified.</li>
 *   <li>Paths use {@link Path}, so there are no Windows-only "\\" separators.</li>
 * </ul>
 */
public final class ExcelUtils implements AutoCloseable {

    private final XSSFWorkbook workbook;
    private final Sheet sheet;
    private final DataFormatter formatter = new DataFormatter();

    private ExcelUtils(XSSFWorkbook workbook, String sheetName) {
        this.workbook = workbook;
        this.sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            throw new IllegalArgumentException("No sheet named '" + sheetName + "'");
        }
    }

    /** Opens {@code testdata/<fileName>.xlsx} from the classpath. */
    public static ExcelUtils openTestData(String fileName, String sheetName) {
        String resource = "testdata/" + fileName + ".xlsx";
        try (InputStream in = ExcelUtils.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalArgumentException("Test data not found on the classpath: " + resource);
            }
            return new ExcelUtils(new XSSFWorkbook(in), sheetName);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + resource, e);
        }
    }

    /** The cell as the text Excel shows; empty for a missing cell. */
    public String getCellData(int rowNumber, int cellNumber) {
        Row row = sheet.getRow(rowNumber);
        return row == null ? "" : formatter.formatCellValue(row.getCell(cellNumber));
    }

    /** Number of data rows, not counting the header row. */
    public int getRowCountInSheet() {
        return sheet.getLastRowNum() - sheet.getFirstRowNum();
    }

    /** Sets a cell in memory. Call {@link #saveAs(Path)} to write the workbook out. */
    public void setCellValue(int rowNum, int cellNum, String value) {
        Row row = sheet.getRow(rowNum) == null ? sheet.createRow(rowNum) : sheet.getRow(rowNum);
        Cell cell = row.getCell(cellNum) == null ? row.createCell(cellNum) : row.getCell(cellNum);
        cell.setCellValue(value);
    }

    /** Writes the workbook, with any results set, to {@code target}, creating folders as needed. */
    public void saveAs(Path target) {
        try {
            Files.createDirectories(target.toAbsolutePath().getParent());
            try (OutputStream out = Files.newOutputStream(target)) {
                workbook.write(out);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + target, e);
        }
    }

    @Override
    public void close() {
        try {
            workbook.close();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
