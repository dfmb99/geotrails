package pt.unl.fct.di.apdc.geotrails.utils;

import java.io.IOException;
import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.google.cloud.storage.Acl;
import com.google.cloud.storage.Acl.Role;
import com.google.cloud.storage.Acl.User;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.Storage.BlobTargetOption;
import com.google.cloud.storage.Storage.PredefinedAcl;
import com.google.cloud.storage.StorageOptions;

import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServerException;

@Slf4j
@Service
public class CloudStorage {

	@Autowired
	private Storage storage;

	private static final String BUCKET = "geotrails.appspot.com";

	public void uploadPublic(String name, MultipartFile file) {
		try {
			BlobId id = BlobId.of(BUCKET, name);
			BlobInfo info = BlobInfo.newBuilder(id)
					.setContentType(file.getContentType()).build();
			storage.create(info, file.getBytes(), BlobTargetOption.predefinedAcl(PredefinedAcl.PUBLIC_READ));
		} catch (IOException e) {
			throw new InternalServerException("Storage error.");
		}
	}

	public void download(String name) {
		Blob b = storage.get(BlobId.of(BUCKET, name));
		b.getAcl().forEach((a) -> log.info(a.toString()));
	}
}