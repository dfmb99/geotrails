package pt.unl.fct.di.apdc.geotrails.utils.office;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.ConditionalFormattingRule;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.PatternFormatting;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.SheetConditionalFormatting;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class Excel {

	private XSSFWorkbook workbook;
	private XSSFSheet current;
	private XSSFCellStyle style;
	private XSSFFont font;
	private int columns, rows;

	Excel(String sheet) {
		this.workbook = new XSSFWorkbook();
		this.current = workbook.createSheet(sheet);
		this.style = workbook.createCellStyle();
	}

	public static Excel newInstance(String sheet) {
		return new Excel(sheet);
	}

	public void setFont(String name, Color color, int height, boolean italic, boolean bold) {
		font = workbook.createFont();
		font.setFontName(name);
		font.setColor(new XSSFColor(toBytes(color), new DefaultIndexedColorMap()));
		font.setFontHeightInPoints((short) height);
		font.setItalic(italic);
		font.setBold(bold);
		style.setFont(font);
	}

	public void setStyle(HorizontalAlignment horizontal, VerticalAlignment vertical, Color forColor, Color backColor,
			int ident) {
		style = workbook.createCellStyle();
		style.setAlignment(horizontal);
		style.setVerticalAlignment(vertical);
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		style.setFillForegroundColor(new XSSFColor(toBytes(forColor), new DefaultIndexedColorMap()));
		style.setFillBackgroundColor(new XSSFColor(toBytes(backColor), new DefaultIndexedColorMap()));
		style.setIndention((short) ident);
	}

	public void setHeader(List<Object> header) {
		Row headerRow = current.createRow(0);
		columns = Math.max(columns, header.size());
		for (int i = 0; i < header.size(); i++) {
			Cell cell = headerRow.createCell(i);
			cell.setCellStyle(style);
			Object obj = header.get(i);
			if (obj instanceof String)
				cell.setCellValue((String) obj);
			else if (obj instanceof Integer)
				cell.setCellValue((Integer) obj);
			else if (obj instanceof Double)
				cell.setCellValue((Double) obj);
			else if (obj instanceof Float)
				cell.setCellValue((Float) obj);
		}
		current.setFitToPage(true);
		rows = 1;
	}

	public void addRow(List<Object> data) {
		Row row = current.createRow(rows++);
		for (int i = 0; i < data.size(); i++) {
			Cell cell = row.createCell(i);
			cell.setCellStyle(style);
			Object obj = data.get(i);
			cell.setCellStyle(style);
			if (obj instanceof String)
				cell.setCellValue((String) obj);
			else if (obj instanceof Integer)
				cell.setCellValue((Integer) obj);
			else if (obj instanceof Double)
				cell.setCellValue((Double) obj);
			else if (obj instanceof Float)
				cell.setCellValue((Float) obj);
			else if (obj instanceof ExcelFormula) {
				cell.setCellFormula(((ExcelFormula) obj).formula);
			}
		}
	}

	public void addRows(List<List<Object>> data) {
		data.forEach(r -> addRow(r));
	}

	public void addConditionalFormatting(String[] rules, Color[] colors, String[] regions) {
		SheetConditionalFormatting sheetCF = current.getSheetConditionalFormatting();
		for (int i = 0; i < rules.length; i++) {
			ConditionalFormattingRule rule = sheetCF.createConditionalFormattingRule(rules[i]);
			PatternFormatting fill = rule.createPatternFormatting();
			fill.setFillBackgroundColor(new XSSFColor(toBytes(colors[i]), new DefaultIndexedColorMap()));
			current.getSheetConditionalFormatting().addConditionalFormatting(
					new CellRangeAddress[] { CellRangeAddress.valueOf(regions[i]) },
					new ConditionalFormattingRule[] { rule });
		}
	}

	public void create(OutputStream stream) {
		try {
			for (int i = 0; i < columns; i++)
				current.autoSizeColumn(i);
			workbook.write(stream);
			workbook.close();
		} catch (IOException e) {
			throw new RuntimeException();
		}
	}

	private static byte[] toBytes(Color color) {
		return new byte[] { (byte) color.getRed(), (byte) color.getGreen(), (byte) color.getBlue() };
	}
}