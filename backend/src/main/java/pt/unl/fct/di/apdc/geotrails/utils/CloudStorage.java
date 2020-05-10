package pt.unl.fct.di.apdc.geotrails.utils;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.UNKNOWN;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.FILE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import java.io.IOException;
import java.net.URI;
import java.util.Base64;
import org.springframework.web.multipart.MultipartFile;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.Blob.BlobSourceOption;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.Storage.BlobTargetOption;
import com.google.cloud.storage.Storage.PredefinedAcl;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.configuration.BeanUtils;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServerException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptableException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;

@Slf4j
public class CloudStorage {

	private static Storage storage = BeanUtils.getBean(Storage.class);

	private static final String GCS = "https://storage.googleapis.com/";
	private static final String BUCKET = "geotrails.appspot.com";

	public enum CloudStorageFolder {

		PROFILE_PICS("profpics/"), 
		SYSTEM("system/"),
		SYSTEM_EMAIL("system/email/"),
		SYSTEM_DOCS("system/docs/");

		private final String value;

		CloudStorageFolder(String string) {
			this.value = string;
		}

		public String getValue() {
			return value;
		}

		@Override
		public String toString() {
			return value;
		}
	}

	public enum CloudStorageType {

		IMAGES("jpg, jpeg, png, gif"),
		HTML("html"),
		JSON("json");

		private final String value;

		private CloudStorageType(String val) {
			this.value = val;
		}

		public String getValue() {
			return value;
		}

		@Override
		public String toString() {
			return value;
		}
	}

	public static void uploadPrivate(String name, CloudStorageFolder folder, CloudStorageType type,
			MultipartFile file) {
		validate(file.getOriginalFilename(), type);
		doUpload(name, folder, type, bytes(file), PredefinedAcl.PROJECT_PRIVATE);
	}

	public static void uploadPrivate(String name, CloudStorageFolder folder, CloudStorageType type, byte[] bytes) {
		validate(name, type);
		doUpload(name, folder, type, bytes, PredefinedAcl.PROJECT_PRIVATE);
	}

	public static String uploadPublic(String name, CloudStorageFolder folder, CloudStorageType type,
			MultipartFile file) {
		validate(file.getOriginalFilename(), type);
		String base64 = encode(name);
		return doUpload(base64, folder, type, bytes(file), PredefinedAcl.PUBLIC_READ);
	}

	public static String getPublic(String name, CloudStorageFolder folder) {
		String base64 = encode(name);
		Blob blob = storage.get(id(folder.toString() + base64));
		if (blob != null) {
			log.info(got(FILE, name));
			return parse(folder.toString() + base64);
		}
		log.info(notFound(FILE, name));
		return null;
	}

	public static byte[] getPrivate(String name, CloudStorageFolder folder) {
		Blob blob = storage.get(id(folder.toString() + name));
		if (blob != null) {
			log.info(got(FILE, name));
			return blob.getContent(BlobSourceOption.generationMatch());
		}
		log.info(notFound(FILE, name));
		return null;
	}

	public static void delete(String name, CloudStorageFolder folder) {
		if (!storage.delete(id(encode(folder.toString() + name)))) {
			throw new NotFoundException(notFound(FILE, name));
		}
		log.info(deleted(FILE, name));
	}

	private static byte[] bytes(MultipartFile file) {
		try {
			return file.getBytes();
		} catch (IOException e) {
			throw new InternalServerException(UNKNOWN);
		}
	}

	private static String doUpload(String name, CloudStorageFolder folder, CloudStorageType type, byte[] file,
			PredefinedAcl acl) {
		BlobId id = id(folder.toString() + name);
		BlobInfo info = BlobInfo.newBuilder(id).setCacheControl("no-cache,max-age=0").build();
		storage.create(info, file, BlobTargetOption.predefinedAcl(acl));
		log.info(created(FILE, name));
		return parse(folder.toString() + name);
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
		for (String s : values) {
			if (file.endsWith(s))
				return;
		}
		throw new NotAcceptableException("Wrong media type. Must be one of " + type.value + ".");
	}
}