package pt.unl.fct.di.apdc.geotrails.utils.pdf;

import java.awt.Color;
import java.io.IOException;
import java.util.Vector;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

public class TextBuilder {

	private PDFBuilder builder;
	private PDFont font;
	private float size;
	private Align align;
	private String text;
	private boolean type;
	private Color color;
	private int tab;
	private Spacing lines, element;

	public TextBuilder(PDFBuilder builder) {
		this.builder = builder;
		this.font = PDType1Font.TIMES_ROMAN;
		this.size = 11;
		this.type = false;
		this.color = Color.BLACK;
		this.tab = 0;
		this.align = Align.NONE;
		this.lines = Spacing.SMALL;
		this.element = Spacing.SMALL;
	}

	public TextBuilder withTitle(String title) {
		this.text = title;
		this.type = true;
		return this;
	}

	public TextBuilder withParagraph(String text) {
		this.text = text;
		this.type = false;
		return this;
	}

	public TextBuilder withFont(PDFont font, float size) {
		this.font = font;
		this.size = size;
		return this;
	}

	public TextBuilder withColor(Color color) {
		this.color = color;
		return this;
	}

	public TextBuilder withTabSize(int tab) {
		this.tab = tab;
		return this;
	}

	public TextBuilder withAlign(Align align) {
		this.align = align;
		return this;
	}

	public TextBuilder withLineSpacing(Spacing spc) {
		this.lines = spc;
		return this;
	}

	public TextBuilder withElementSpacing(Spacing spc) {
		this.element = spc;
		return this;
	}

	public PDFBuilder create() {
		try {
			PDPage page = builder.page;
			PDPageContentStream stream = builder.stream;
			stream.setNonStrokingColor(color);
			final float width = page.getMediaBox().getWidth() - 2 * 60;
			float sx = page.getMediaBox().getLowerLeftX() + 60;
			for (int i = 0; i < tab; i++)
				text = " " + text;
			Vector<String> lines = parseLines(text, width, this.size, font);
			stream.beginText();
			stream.setFont(font, this.size);
			if (type && align == Align.CENTER) {
				float titleWidth = font.getStringWidth(text) / 1000 * this.size;
				sx = (page.getMediaBox().getWidth() - titleWidth) / 2;
			}
			stream.newLineAtOffset(sx, builder.sy);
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
			builder.sy -= lines.size() * (this.lines.value * this.size) + (element.value / 2 * this.size);
			return builder;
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