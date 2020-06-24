package pt.unl.fct.di.apdc.geotrails.utils.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

public class PDFImage {

	PDImageXObject img;
	String hyperlink;

	public PDFImage(PDF pdf, String url) {
		try {
			img = PDImageXObject.createFromByteArray(pdf.document, fromURL(url), null);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public void withWidth(int w) {
		img.setWidth(w);
	}

	public void withHeigth(int h) {
		img.setHeight(h);
	}
	
	public void setHyperlink(String uri) {
		hyperlink = uri;
	}
	
	private byte[] fromURL(String url) {
		try {
			URL uri = new URL(url);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			InputStream is = uri.openStream();
			byte[] buffer = new byte[4096];
			int n;
			while ((n = is.read(buffer)) > 0)
				baos.write(buffer, 0, n);
			return baos.toByteArray();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}