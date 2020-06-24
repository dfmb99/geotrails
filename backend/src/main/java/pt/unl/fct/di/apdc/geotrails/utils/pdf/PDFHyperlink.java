package pt.unl.fct.di.apdc.geotrails.utils.pdf;

import java.awt.Color;
import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.interactive.action.PDActionURI;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink;

public class PDFHyperlink {

	PDF pdf;
	Color color;
	String hyperlink, text;
	Align align;
	PDFont font;
	float size;

	public PDFHyperlink(PDF pdf) {
		this.pdf = pdf;
		color = Color.BLUE;
	}

	public void setColor(Color color) {
		this.color = color;
	}

	public void setHyperlink(String hyperlink) {
		this.hyperlink = hyperlink;
	}

	public void setText(String text) {
		this.text = text;
	}

	public void setAlign(Align align) {
		this.align = align;
	}

	public void setFont(PDFont font) {
		this.font = font;
	}

	public void setSize(float size) {
		this.size = size;
	}

	void draw() {
		try {
			PDPageContentStream stream = pdf.stream;
			stream.setNonStrokingColor(color);
			float sx = pdf.current.getMediaBox().getLowerLeftX() + 60;
			float titleWidth = font.getStringWidth(text) / 1000 * this.size;
			if (align == Align.CENTER)
				sx = (pdf.current.getMediaBox().getWidth() - titleWidth) / 2;
			stream.beginText();
			stream.setFont(font, size);
			stream.newLineAtOffset(sx, pdf.sy);
			stream.showText(text);
			stream.endText();
			PDAnnotationLink link = new PDAnnotationLink();
			PDActionURI actionURI = new PDActionURI();
			actionURI.setURI(hyperlink);
			link.setAction(actionURI);
			float width = font.getStringWidth(text) / 1000 * size;
			PDRectangle pdRectangle = new PDRectangle();
			pdRectangle.setLowerLeftX(sx);
			pdRectangle.setLowerLeftY(pdf.sy);
			pdRectangle.setUpperRightX(sx + width);
			pdRectangle.setUpperRightY(pdf.sy + size);
			link.setRectangle(pdRectangle);
			pdf.current.getAnnotations().add(link);
			stream.setLineWidth(2);
			stream.setStrokingColor(color);
			stream.moveTo(sx, pdf.sy - 4);
			stream.lineTo(sx + width, pdf.sy - 4);
			stream.stroke();
			pdf.sy -= size;
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}