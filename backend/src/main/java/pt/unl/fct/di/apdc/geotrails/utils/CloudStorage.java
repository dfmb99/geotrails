package pt.unl.fct.di.apdc.geotrails.utils;

import static pt.unl.fct.di.apdc.geotrails.utils.Utils.encode;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.UNKNOWN;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.FILE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import java.io.IOException;
import java.net.URI;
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
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServer500Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFound404Exception;

@Slf4j
public class CloudStorage {

	private static Storage storage = BeanUtils.getBean(Storage.class);

	private static final String GCS = "https://storage.googleapis.com/";
	private static final String BUCKET = "geotrails.appspot.com";

	public enum CloudStorageFolder {

		PROFILE_PICS("profpics/"),
		PATH_PICS("pathpics/"),
		REPORT_PICS("reports/"),
		SYSTEM("system/"),
		SYSTEM_STAGING("system/staging/"),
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

	public static void uploadPrivate(String name, CloudStorageFolder folder, String subfolder, MultipartFile file) {
		doUpload(name, folder, subfolder, bytes(file), PredefinedAcl.PROJECT_PRIVATE);
	}

	public static void uploadPrivate(String name, CloudStorageFolder folder, String subfolder, byte[] bytes) {
		doUpload(name, folder, subfolder, bytes, PredefinedAcl.PROJECT_PRIVATE);
	}

	public static String uploadPublic(String name, CloudStorageFolder folder, String subfolder, MultipartFile file) {
		String base64 = encode(name);
		return doUpload(base64, folder, subfolder, bytes(file), PredefinedAcl.PUBLIC_READ);
	}

	public static String uploadPublic(String name, CloudStorageFolder folder, String subfolder, byte[] file) {
		String base64 = encode(name);
		return doUpload(base64, folder, subfolder, file, PredefinedAcl.PUBLIC_READ);
	}
	
	public static String getPublic(String name, CloudStorageFolder folder, String subfolder) {
		String base64 = encode(name);
		Blob blob = storage.get(id(withSubfolder(folder, subfolder) + base64));
		if (blob != null) {
			log.info(got(FILE, name));
			return parse(withSubfolder(folder, subfolder) + base64);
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

	public static void delete(String name, CloudStorageFolder folder, String subfolder) {
		String base64 = encode(name);
		if (!storage.delete(id(withSubfolder(folder, subfolder) + base64))) {
			throw new NotFound404Exception(notFound(FILE, name));
		}
		log.info(deleted(FILE, name));
	}

	private static byte[] bytes(MultipartFile file) {
		try {
			return file.getBytes();
		} catch (IOException e) {
			throw new InternalServer500Exception(UNKNOWN);
		}
	}

	private static String doUpload(String name, CloudStorageFolder folder, String subfolder, byte[] file, PredefinedAcl acl) {
		BlobId id = id(withSubfolder(folder, subfolder) + name);
		BlobInfo info = BlobInfo.newBuilder(id).setCacheControl("no-cache,max-age=0").build();
		storage.create(info, file, BlobTargetOption.predefinedAcl(acl));
		log.info(created(FILE, name));
		return parse(withSubfolder(folder, subfolder) + name);
	}

	private static String withSubfolder(CloudStorageFolder folder, String sub) {
		if(sub != null)
			return folder.toString() + sub + "/";
		return folder.toString();
	}
	
	private static String parse(String name) {
		return URI.create(GCS + BUCKET + "/" + name).toString();
	}

	private static BlobId id(String id) {
		return BlobId.of(BUCKET, id);
	}
}