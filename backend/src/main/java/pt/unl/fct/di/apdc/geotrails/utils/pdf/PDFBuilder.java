package pt.unl.fct.di.apdc.geotrails.utils.pdf;

import java.io.IOException;
import java.io.OutputStream;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDPageContentStream.AppendMode;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

public class PDFBuilder {

	final PDDocument document;
	PDPage page;
	PDPageContentStream stream;
	Float sy;

	PDFBuilder() {
		this(PDRectangle.A4);
	}

	PDFBuilder(PDRectangle type) {
		try {
			this.document = new PDDocument();
			this.page = new PDPage(type);
			this.stream = new PDPageContentStream(document, page, AppendMode.APPEND, true);
			this.document.addPage(page);
			sy = page.getMediaBox().getUpperRightY() - 80;
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public ImageBuilder withImage(String url) {
		return new ImageBuilder(this, url);
	}

	public TextBuilder withText() {
		return new TextBuilder(this);
	}
	
	public TableBuilder withTable() {
		return new TableBuilder(this);
	}
	
	public TableBuilder withTable(float y) {
		return new TableBuilder(this, y);
	}

	public PDFBuilder withYPadding(float y) {
		this.sy -= y;
		return this;
	}

	public PDFBuilder withY(float y) {
		this.sy = y;
		return this;
	}

	public PDFBuilder newPage() {
		return newPage(PDRectangle.A4);
	}

	public PDFBuilder newPage(PDRectangle type) {
		try {
			this.stream.close();
			this.page = new PDPage(type);
			this.document.addPage(page);
			this.stream = new PDPageContentStream(document, page);
			this.sy = page.getMediaBox().getUpperRightY() - 80;
			return this;
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public void create(OutputStream stream) {
		try {
			this.stream.close();
			document.save(stream);
			document.close();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	void drawImage(PDImageXObject img, float[] vector) {
		try {
			stream.drawImage(img, vector[0], vector[1]);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	float[] center(float x, float y) {
		float midX = page.getMediaBox().getWidth() / 2;
		float midY = page.getMediaBox().getHeight() / 2;
		return new float[] { midX - x / 2, midY - y / 2 };
	}

	public static PDFBuilder newInstance() {
		return new PDFBuilder();
	}

	public static PDFBuilder newInstance(PDRectangle type) {
		return new PDFBuilder(type);
	}
}