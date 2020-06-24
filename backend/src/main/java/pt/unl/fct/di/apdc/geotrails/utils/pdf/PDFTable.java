package pt.unl.fct.di.apdc.geotrails.utils.pdf;

import java.io.IOException;
import java.util.List;
import java.util.function.BiFunction;
import org.apache.pdfbox.pdmodel.PDPage;
import be.quodlibet.boxable.BaseTable;
import be.quodlibet.boxable.Cell;
import be.quodlibet.boxable.Row;

public class PDFTable {

	BaseTable table;
	PDF pdf;

	public PDFTable(PDF pdf) {
		this(pdf, pdf.sy);
	}

	public PDFTable(PDF pdf, float y) {
		try {
			this.pdf = pdf;
			float h = pdf.current.getMediaBox().getHeight();
			float w = pdf.current.getMediaBox().getWidth();
			table = new BaseTable(y, h - 60, 70, w - 80, 40, pdf.document, pdf.current, true, true);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public void addHeader(String title) {
		addStyledHeader(title, null);
	}

	public void addStyledHeader(String title, CellStyle style) {
		Row<PDPage> header = table.createRow(16f);
		style(header.createCell(100, title), style);
		table.addHeaderRow(header);
	}

	public void addHeaders(List<String> headers) {
		addStyledHeaders(headers, 1f, 1f, null);
	}

	public void addHeaders(List<String> headers, Float first, Float last) {
		addStyledHeaders(headers, first, last, null);
	}

	public void addStyledHeaders(List<String> headers, CellStyle style) {
		addStyledHeaders(headers, 1f, 1f, style);
	}

	public void addStyledHeaders(List<String> headers, Float first, Float last, CellStyle style) {
		Row<PDPage> header = table.createRow(14f);
		float percent = 100 / headers.size();
		float prevF = first;
		float prevL = last;
		first = percent * prevF;
		last = percent * prevL;
		percent = (100 - ((prevL + prevF) * percent)) / (headers.size() - 2);
		for (int i = 0; i < headers.size(); i++) {
			if (i == 0 && first != null) {
				style(header.createCell(first, headers.get(i)), style);
				continue;
			}
			if (i == headers.size() - 1 && last != null) {
				style(header.createCell(last, headers.get(i)), style);
				continue;
			}
			style(header.createCell(percent, headers.get(i)), style);
		}
		table.addHeaderRow(header);
	}

	private static Integer[] ints(Integer... ints) {
		return ints;
	}

	public void addConditionalStyledHeaders(List<String> headers, Float first, Float last,
			BiFunction<String, Integer[], CellStyle> condition) {
		Row<PDPage> header = table.createRow(14f);
		float percent = 100 / headers.size();
		float prevF = first;
		float prevL = last;
		first = percent * prevF;
		last = percent * prevL;
		percent = (100 - ((prevL + prevF) * percent)) / (headers.size() - 1);
		for (int i = 0; i < headers.size(); i++) {
			String str = headers.get(i);
			if (i == 0 && first != null) {
				style(header.createCell(first, str), condition.apply(str, ints(i, headers.size())));
				continue;
			}
			if (i == headers.size() - 1 && last != null) {
				style(header.createCell(last, str), condition.apply(str, ints(i, headers.size())));
				continue;
			}
			style(header.createCell(percent, str), condition.apply(str, ints(i, headers.size())));
		}
		table.addHeaderRow(header);
	}

	public void addRow(List<String> data) {
		addStyledRow(data, null);
	}

	public void addStyledRow(List<String> data, CellStyle style) {
		Row<PDPage> row = table.createRow(14f);
		for (String o : data) {
			style(row.createCell(o), style);
		}
	}

	public void addRows(List<List<String>> data) {
		data.forEach(c -> addRow(c));
	}

	public void addStyledRows(List<List<String>> data, CellStyle style) {
		data.forEach(r -> addStyledRow(r, style));
	}

	public void addConditionalStyleRow(List<String> data, BiFunction<String, Integer[], CellStyle> condition) {
		Row<PDPage> row = table.createRow(14f);
		for (int i = 0; i < data.size(); i++) {
			String str = data.get(i);
			style(row.createCell(str), condition.apply(str, ints(i, data.size())));
		}
	}

	public void addConditionStyledRows(List<List<String>> data, BiFunction<String, Integer[], CellStyle> condition) {
		data.forEach(r -> addConditionalStyleRow(r, condition));
	}

	public void addFooter(List<String> data) {
		addStyledFooter(data, null);
	}

	public void addStyledFooter(List<String> data, CellStyle style) {
		Row<PDPage> row = table.createRow(16f);
		for (String o : data) {
			style(row.createCell(o), style);
		}
	}

	public void addConditionalStyledFooter(List<String> data,
			BiFunction<String, Integer[], CellStyle> condition) {
		Row<PDPage> row = table.createRow(16f);
		for (int i = 0; i < data.size(); i++) {
			String str = data.get(i);
			style(row.createCell(str), condition.apply(str, ints(i, data.size())));
		}
	}

	private static void style(Cell<PDPage> cell, CellStyle style) {
		if (style == null)
			return;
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