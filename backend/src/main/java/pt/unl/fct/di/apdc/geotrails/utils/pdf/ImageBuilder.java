package pt.unl.fct.di.apdc.geotrails.utils.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

public class ImageBuilder {

	private PDImageXObject img;
	private PDFBuilder builder;

	public ImageBuilder(PDFBuilder builder, String url) {
		try {
			img = PDImageXObject.createFromByteArray(builder.document, fromURL(url), null);
			this.builder = builder;
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public ImageBuilder withWidth(int w) {
		img.setWidth(w);
		return this;
	}

	public ImageBuilder withHeigth(int h) {
		img.setHeight(h);
		return this;
	}

	public PDFBuilder create() {
		builder.drawImage(img, builder.center(img.getWidth(), img.getHeight()));
		return builder;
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