package pt.unl.fct.di.apdc.geotrails.utils;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelBuilder {

	private XSSFWorkbook workbook;
	private XSSFSheet current;
	private XSSFCellStyle style;
	private XSSFFont font;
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
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		style.setFillForegroundColor(forColor);
		style.setFillBackgroundColor(backColor);
		style.setIndention(ident);
		return this;
	}
	
	public ExcelBuilder withStyle(HorizontalAlignment horizontal, VerticalAlignment vertical, short forColor,
			byte[] backColor, short ident) {
		style = workbook.createCellStyle();
		style.setAlignment(horizontal);
		style.setVerticalAlignment(vertical);
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		style.setFillForegroundColor(forColor);
		style.setFillBackgroundColor(new XSSFColor(backColor, new DefaultIndexedColorMap()));
		style.setIndention(ident);
		return this;
	}
	
	public ExcelBuilder withStyle(HorizontalAlignment horizontal, VerticalAlignment vertical, byte[] forColor,
			short backColor, short ident) {
		style = workbook.createCellStyle();
		style.setAlignment(horizontal);
		style.setVerticalAlignment(vertical);
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		style.setFillForegroundColor(new XSSFColor(forColor, new DefaultIndexedColorMap()));
		style.setFillBackgroundColor(backColor);
		style.setIndention(ident);
		return this;
	}
	
	public ExcelBuilder withStyle(HorizontalAlignment horizontal, VerticalAlignment vertical, byte[] forColor,
			byte[] backColor, short ident) {
		style = workbook.createCellStyle();
		style.setAlignment(horizontal);
		style.setVerticalAlignment(vertical);
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		style.setFillForegroundColor(new XSSFColor(forColor, new DefaultIndexedColorMap()));
		style.setFillBackgroundColor(new XSSFColor(backColor, new DefaultIndexedColorMap()));
		style.setIndention(ident);
		return this;
	}

	public ExcelBuilder withHeader(List<Object> header) {
		Row headerRow = current.createRow(0);
		style.setFont(font);
		columns = Math.max(columns, header.size());
		for(int i = 0; i < header.size(); i++) {
			Cell cell = headerRow.createCell(i);
			cell.setCellStyle(style);
			Object obj = header.get(i);
			if(obj instanceof String) 
				cell.setCellValue((String)obj);
			else if(obj instanceof Integer) 
				cell.setCellValue((Integer) obj);
			else if(obj instanceof Double) 
				cell.setCellValue((Double) obj);
			else if(obj instanceof Float) 
				cell.setCellValue((Float) obj);
		}
		current.setFitToPage(true);
		rows = 1;
		return this;
	}
	
	public ExcelBuilder withRows(List<List<Object>> data) {
		style.setFont(font);
		data.forEach(list -> {
			Row row = current.createRow(rows++);
			for(int i = 0; i < list.size(); i++) {
				Cell cell = row.createCell(i);
				cell.setCellStyle(style);
				Object obj = list.get(i);
				cell.setCellStyle(style);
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
	
	public void create(OutputStream stream) throws IOException {
		for(int i = 0; i < columns; i++) 
            current.autoSizeColumn(i);
		workbook.write(stream);
		workbook.close();
	}
}