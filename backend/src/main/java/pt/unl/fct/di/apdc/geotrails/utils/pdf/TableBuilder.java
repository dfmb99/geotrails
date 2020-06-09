package pt.unl.fct.di.apdc.geotrails.utils.pdf;

import java.io.IOException;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.apache.pdfbox.pdmodel.PDPage;

import be.quodlibet.boxable.BaseTable;
import be.quodlibet.boxable.Cell;
import be.quodlibet.boxable.Row;

public class TableBuilder {

	private PDFBuilder builder;
	private BaseTable table;

	TableBuilder(PDFBuilder builder) {
		try {
			this.builder = builder;
			float h = builder.page.getMediaBox().getHeight();
			float w = builder.page.getMediaBox().getWidth();
			float y = builder.page.getMediaBox().getUpperRightY() - 40;
			System.out.println(y);
			table = new BaseTable(y, h - 60, 70, w - 80, 40, builder.document, builder.page, true, true);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
	
	TableBuilder(PDFBuilder builder, float y) {
		try {
			this.builder = builder;
			float h = builder.page.getMediaBox().getHeight();
			float w = builder.page.getMediaBox().getWidth();
			table = new BaseTable(y, h - 60, 70, w - 80, 40, builder.document, builder.page, true, true);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public TableBuilder withHeader(String title) {
		Row<PDPage> header = table.createRow(15f);
		header.createCell(100, title);
		table.addHeaderRow(header);
		return this;
	}

	public TableBuilder withHeaders(List<String> titles, Float firstMultiplier) {
		Row<PDPage> header = table.createRow(15f);
		float percent = 100 / titles.size();
		for (int i = 0; i < titles.size(); i++) {
			if (i == 0 && firstMultiplier != null) {
				header.createCell(percent * firstMultiplier, titles.get(i));
				percent = (100 - (2 * percent)) / (titles.size() - 1);
			}
			header.createCell(percent, titles.get(i));
		}
		table.addHeaderRow(header);
		return this;
	}

	public TableBuilder withStyledHeaders(List<String> titles, Float firstMultiplier, TableCellStyle style) {
		Row<PDPage> header = table.createRow(15f);
		float percent = 100 / titles.size();
		for (int i = 0; i < titles.size(); i++) {
			if (i == 0 && firstMultiplier != null) {
				style(header.createCell(percent * firstMultiplier, titles.get(i)), style);
				percent = (100 - (firstMultiplier * percent)) / (titles.size() - 1);
				continue;
			}
			style(header.createCell(percent, titles.get(i)), style);
		}
		table.addHeaderRow(header);
		return this;
	}

	public TableBuilder withStyledHeader(String title, TableCellStyle style) {
		Row<PDPage> header = table.createRow(15f);
		style(header.createCell(100, title), style);
		table.addHeaderRow(header);
		return this;
	}

	public TableBuilder withRow(List<String> data) {
		Row<PDPage> row = table.createRow(15f);
		data.forEach(cell -> {
			row.createCell(cell);
		});
		return this;
	}
	
	public TableBuilder withRows(List<List<String>> data) {
		data.forEach(row -> {
			Row<PDPage> r = table.createRow(15f);
			row.forEach(cell -> {
				r.createCell(cell);
			});
		});
		return this;
	}
	
	public TableBuilder withStyledRow(List<String> data, TableCellStyle style) {
		Row<PDPage> row = table.createRow(15f);
		data.forEach(cell -> {
			style(row.createCell(cell), style);
		});
		return this;
	}
	
	public TableBuilder withStyledRows(List<List<String>> data, TableCellStyle style) {
		data.forEach(row -> {
			Row<PDPage> r = table.createRow(15f);
			row.forEach(cell -> {
				style(r.createCell(cell), style);
			});
		});
		return this;
	}
	
	public TableBuilder withConditionalStyleRow(List<String> data, Function<String, TableCellStyle> condition) {
		Row<PDPage> row = table.createRow(15f);
		data.forEach(cell -> {
			style(row.createCell(cell), condition.apply(cell));
		});
		return this;
	}
	
	public TableBuilder withConditionalAndLastStyelRow(List<String> data, BiFunction<String, Boolean, TableCellStyle> condition) {
		Row<PDPage> row = table.createRow(15f);
		for(int i = 0; i < data.size(); i++)
			style(row.createCell(data.get(i)), condition.apply(data.get(i), i < data.size()-1));
		return this;
	}
	
	public TableBuilder withConditionalStyleRows(List<List<String>> data, Function<String, TableCellStyle> condition) {
		data.forEach(row -> {
			Row<PDPage> r = table.createRow(15f);
			row.forEach(cell -> {
				style(r.createCell(cell), condition.apply(cell));
			});
		});
		return this;
	}
	
	public TableBuilder withConditionalAndLastStyelRows(List<List<String>> data, BiFunction<String, Boolean, TableCellStyle> condition) {
		data.forEach(row -> {
			Row<PDPage> r = table.createRow(15f);
			for(int i = 0; i < row.size(); i++)
				style(r.createCell(row.get(i)), condition.apply(row.get(i), i < row.size()-1));
		});
		return this;
	}

	public PDFBuilder create() {
		try {
			table.draw();
			return builder;
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public static void style(Cell<PDPage> cell, TableCellStyle style) {
		if (style.backgroudColor != null)
			cell.setFillColor(style.backgroudColor);
		if (style.fontSize != null)
			cell.setFontSize(style.fontSize);
		if (style.horizontal != null)
			cell.setAlign(style.horizontal);
		if (style.lineSpacing != null)
			cell.setLineSpacing(style.lineSpacing);
		if (style.lineStyle != null)
			cell.setBorderStyle(style.lineStyle);
		if (style.textColor != null)
			cell.setTextColor(style.textColor);
		if (style.vertical != null)
			cell.setValign(style.vertical);
		if (style.font != null)
			cell.setFont(style.font);
	}
}