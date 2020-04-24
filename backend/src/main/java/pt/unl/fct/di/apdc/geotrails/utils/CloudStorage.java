package pt.unl.fct.di.apdc.geotrails.utils;

import java.io.IOException;
import java.net.URI;
import java.util.Base64;
import org.springframework.web.multipart.MultipartFile;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.Storage.BlobTargetOption;
import com.google.cloud.storage.Storage.PredefinedAcl;
import pt.unl.fct.di.apdc.geotrails.configuration.BeanUtils;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServerException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptableException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;

public class CloudStorage {

	private static Storage storage = BeanUtils.getBean(Storage.class);

	private static final String GCS = "https://storage.googleapis.com/";
	private static final String BUCKET = "geotrails.appspot.com";


	public enum CloudStorageFolder {

		PROFILE_PICS("profile pics/"),
		SYSTEM("system/");

		private final String value;

		CloudStorageFolder(String string) {
			this.value = string;
		}

		@Override
		public String toString() {
			return value;
		}
	}
	
	public enum CloudStorageType {
		
		IMAGES("jpg, jpeg, png, gif");
		
		private final String value;
		
		private CloudStorageType(String val) {
			this.value = val;
		}
		
		@Override
		public String toString() {
			return value;
		}
	}
	
	public static String uploadPublic(String name, CloudStorageFolder folder, CloudStorageType type, MultipartFile file) {
		try {
			validate(name, type);
			String base64 = encode(folder.toString() + name);
			BlobId id = id(base64);
			BlobInfo info = BlobInfo.newBuilder(id).setContentType(file.getContentType()).build();
			storage.create(info, file.getBytes(), BlobTargetOption.predefinedAcl(PredefinedAcl.PUBLIC_READ));
			return parse(base64);
		} catch (IOException e) {
			throw new InternalServerException("Storage error.");
		}
	}

	public static String getPublic(String name, CloudStorageFolder folder) {
		String base64 = encode(folder.toString() + name);
		Blob blob = storage.get(id(base64));
		if (blob != null)
			return parse(base64);
		return null;
	}

	public static void delete(String name, CloudStorageFolder folder) {
		if(!storage.delete(id(encode(folder.toString() + name))))
			throw new NotFoundException("");
	}

	private static String parse(String name) {
		return URI.create(GCS + BUCKET + "/" + name).toString();
	}

	private static BlobId id(String id) {
		return BlobId.of(BUCKET, id);
	}

	private static String encode(String s) {
		return Base64.getUrlEncoder().encodeToString(s.getBytes());
	}
	
	private static void validate(String file, CloudStorageType type) {
		String[] values = type.value.split(",");
		for(String s : values)
			if(file.endsWith(s))
				return;
		throw new NotAcceptableException("Wrong media type. Must be one of " + type.value + ".");
	}
}