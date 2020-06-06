package pt.unl.fct.di.apdc.geotrails.utils;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelBuilder {

	private Workbook workbook;
	private Sheet current;
	private CellStyle style;
	private Font font;
	private int columns, rows;

	ExcelBuilder(String sheet) {
		this.workbook = new XSSFWorkbook();
		this.current = workbook.createSheet(sheet);
	}
	
	public static ExcelBuilder newInstance(String sheet) {
		return new ExcelBuilder(sheet);
	}

	public ExcelBuilder withFont(String name, short color, short height, boolean italic, boolean bold) {
		font = workbook.createFont();
		font.setFontName(name);
		font.setColor(color);
		font.setFontHeightInPoints(height);
		font.setItalic(italic);
		font.setBold(bold);
		return this;
	}

	public ExcelBuilder withStyle(HorizontalAlignment horizontal, VerticalAlignment vertical, short forColor,
			short backColor, short ident) {
		style = workbook.createCellStyle();
		style.setAlignment(horizontal);
		style.setVerticalAlignment(vertical);
		style.setFillForegroundColor(forColor);
		style.setFillBackgroundColor(backColor);
		style.setIndention(ident);
		return this;
	}

	public ExcelBuilder withHeader(List<String> header) {
		Row headerRow = current.createRow(0);
		style.setFont(font);
		columns = Math.max(columns, header.size());
		for(int i = 0; i < header.size(); i++) {
			Cell cell = headerRow.createCell(i);
			cell.setCellStyle(style);
			cell.setCellValue(header.get(i));
		}
		current.setFitToPage(true);
		rows = 1;
		return this;
	}
	
	public ExcelBuilder withData(List<List<Object>> data) {
		data.forEach(list -> {
			Row row = current.createRow(rows++);
			for(int i = 0; i < list.size(); i++) {
				Cell cell = row.createCell(i);
				cell.setCellStyle(style);
				Object obj = list.get(i);
				if(obj instanceof String)
					cell.setCellValue((String)obj);
				else if(obj instanceof Integer)
					cell.setCellValue((Integer) obj);
				else if(obj instanceof Double)
					cell.setCellValue((Double) obj);
				else if(obj instanceof Float)
					cell.setCellValue((Float) obj);
			}
		});
		return this;
	}
	
	public void create() throws IOException {
		for(int i = 0; i < columns; i++) 
            current.autoSizeColumn(i);
		FileOutputStream s = new FileOutputStream("excel.xlsx");
		workbook.write(s);
		s.close();
		workbook.close();
	}
}