package pt.unl.fct.di.apdc.geotrails.utils.pdf;

import java.awt.Color;
import java.io.IOException;
import java.util.Vector;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

public class PDFParagraph {

	private PDF pdf;
	private PDFont font;
	private float size;
	private Align align;
	private String text;
	private boolean type;
	private Color color;
	private int tab;
	private Spacing lines, element;

	public PDFParagraph(PDF pdf) {
		this.pdf = pdf;
		this.font = PDType1Font.TIMES_ROMAN;
		this.size = 12;
		this.type = false;
		this.color = Color.BLACK;
		this.tab = 0;
		this.align = Align.NONE;
		this.lines = Spacing.SMALL;
		this.element = Spacing.SMALL;
	}

	public void setFont(PDFont font) {
		this.font = font;
	}

	public void setSize(float size) {
		this.size = size;
	}

	public void setAlign(Align align) {
		this.align = align;
	}

	public void setText(String text) {
		this.text = text;
	}

	public void setParagraph() {
		this.type = false;
	}
	
	public void setTitle() {
		this.type = true;
	}

	public void setColor(Color color) {
		this.color = color;
	}

	public void setTab(int tab) {
		this.tab = tab;
	}

	public void setLines(Spacing lines) {
		this.lines = lines;
	}

	public void setElement(Spacing element) {
		this.element = element;
	}

	void draw() {
		try {
			PDPageContentStream stream = pdf.stream;
			stream.setNonStrokingColor(color);
			final float width = pdf.current.getMediaBox().getWidth() - 2 * 60;
			float sx = pdf.current.getMediaBox().getLowerLeftX() + 60;
			for (int i = 0; i < tab; i++)
				text = " " + text;
			Vector<String> lines = parseLines(text, width, this.size, font);
			stream.beginText();
			stream.setFont(font, this.size);
			if (type && align == Align.CENTER) {
				float titleWidth = font.getStringWidth(text) / 1000 * this.size;
				sx = (pdf.current.getMediaBox().getWidth() - titleWidth) / 2;
			}
			stream.newLineAtOffset(sx, pdf.sy);
			for (String line : lines) {
				float charSpacing = 0;
				if (!type && align == Align.JUSTIFY && line.length() > 1) {
					float size = this.size * font.getStringWidth(line) / 1000;
					float free = width - size;
					if (free > 0 && !lines.get(lines.size() - 1).equals(line))
						charSpacing = free / (line.length() - 1);
				}
				stream.setCharacterSpacing(charSpacing);
				stream.showText(line);
				stream.newLineAtOffset(0, -this.lines.value * this.size);
			}
			stream.endText();
			pdf.sy -= lines.size() * (this.lines.value * this.size) + (element.value / 2 * this.size);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	private static Vector<String> parseLines(String text, float width, float fontSize, PDFont font) {
		try {
			Vector<String> lines = new Vector<String>();
			int lastSpace = -1;
			while (text.length() > 0) {
				int spaceIndex = text.indexOf(' ', lastSpace + 1);
				if (spaceIndex < 0)
					spaceIndex = text.length();
				String subString = text.substring(0, spaceIndex);
				float size = fontSize * font.getStringWidth(subString) / 1000;
				if (size > width) {
					if (lastSpace < 0)
						lastSpace = spaceIndex;
					subString = text.substring(0, lastSpace);
					lines.add(subString);
					text = text.substring(lastSpace).trim();
					lastSpace = -1;
				} else if (spaceIndex == text.length()) {
					lines.add(text);
					text = "";
				} else
					lastSpace = spaceIndex;
			}
			return lines;
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}