package pt.unl.fct.di.apdc.geotrails.utils;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.UNKNOWN;
import java.io.IOException;

import com.google.cloud.language.v1.Document;
import com.google.cloud.language.v1.LanguageServiceClient;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServerException;

public class CloudLanguage {

	public void analyze() {
		try (LanguageServiceClient lsc = LanguageServiceClient.create()) {
			lsc.analyzeSentiment(Document.getDefaultInstance()).getDocumentSentiment();
		} catch (IOException e) {
			throw new InternalServerException(UNKNOWN);
		}
	}
	
}