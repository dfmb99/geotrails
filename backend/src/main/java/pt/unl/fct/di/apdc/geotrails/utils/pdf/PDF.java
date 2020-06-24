package pt.unl.fct.di.apdc.geotrails.utils.pdf;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDPageContentStream.AppendMode;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.interactive.action.PDActionURI;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink;

public class PDF {

	PDRectangle type;
	PDDocument document;
	PDPage current;
	PDPageContentStream stream;
	Float sy;
	boolean isHorizontal;
	
	private PDF(PDRectangle type, boolean horizontal) {
		try {
			
			this.type = type;
			this.isHorizontal = horizontal;
			this.document = new PDDocument();
			this.current = new PDPage(type);
			this.stream = new PDPageContentStream(document, current, AppendMode.APPEND, true);
			this.document.addPage(current);
			sy = current.getMediaBox().getUpperRightY() - 80;
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public static PDF newInstance() {
		return new PDF(PDRectangle.A4, false);
	}

	public static PDF newInstance(PDRectangle type) {
		return new PDF(type, false);
	}

	public static PDF newInstanceHorizontal() {
		return new PDF(new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth()), true);
	}
	
	public static PDF newInstanceHorizontal(PDRectangle type) {
		return new PDF(new PDRectangle(type.getHeight(), type.getWidth()), true);
	}

	public void newPage() {
		try {
			this.stream.close();
			this.current = new PDPage(type);
			this.document.addPage(current);
			this.stream = new PDPageContentStream(document, current);
			this.sy = current.getMediaBox().getUpperRightY() - 80;
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public boolean isHorizontal() {
		return isHorizontal;
	}

	public void setY(float y) {
		this.sy = y;
	}

	public void paddingY(float y) {
		this.sy -= y;
	}

	public void drawTable(PDFTable table) {
		try {
			table.table.draw();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public void drawText(PDFParagraph paragraph) {
		paragraph.draw();
	}

	public void drawImage(PDFImage image, float[] pos) {
		try {
			stream.drawImage(image.img, pos[0], pos[1]);
			if (image.hyperlink != null) {
				PDAnnotationLink link = new PDAnnotationLink();
				PDActionURI actionURI = new PDActionURI();
				actionURI.setURI(image.hyperlink);
				link.setAction(actionURI);
				PDRectangle pdRectangle = new PDRectangle();
				float height = image.img.getHeight();
				float width = image.img.getWidth();
				pdRectangle.setLowerLeftX(pos[0]);
				pdRectangle.setLowerLeftY(pos[1]);
				pdRectangle.setUpperRightX(pos[0] + width);
				pdRectangle.setUpperRightY(pos[1] + height);
				link.setRectangle(pdRectangle);
				current.getAnnotations().add(link);
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
	
	public void drawHyperlink(PDFHyperlink hyperlink) {
		hyperlink.draw();
	}

	public void drawImage(PDFImage image) {
		drawImage(image, center(image.img.getWidth(), image.img.getHeight()));
	}

	public void drawPagination() {
		try {
			int total = document.getNumberOfPages();
			for (int i = 0; i < total; i++) {
				PDPage page = document.getPage(i);
				PDPageContentStream stream = new PDPageContentStream(document, page,
						PDPageContentStream.AppendMode.APPEND, false, true);
				stream.setNonStrokingColor(Color.BLACK);
				stream.beginText();
				stream.setFont(PDType1Font.TIMES_ROMAN, 10);
				stream.newLineAtOffset(page.getMediaBox().getWidth() - 60, 40);
				stream.showText(i + 1 + "/" + total);
				stream.endText();
				stream.close();
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public byte[] toByteArray() {
		try {
			ByteArrayOutputStream stream = new ByteArrayOutputStream();
			this.stream.close();
			document.save(stream);
			document.close();
			return stream.toByteArray();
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

	float[] center(float x, float y) {
		float midX = current.getMediaBox().getWidth() / 2;
		float midY = current.getMediaBox().getHeight() / 2;
		return new float[] { midX - x / 2, midY - y / 2 };
	}
}