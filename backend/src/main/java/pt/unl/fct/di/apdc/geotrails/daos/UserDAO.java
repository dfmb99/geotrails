package pt.unl.fct.di.apdc.geotrails.daos;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.USER)
public class UserDAO implements DAO {

	private static final long serialVersionUID = -1588872382483177082L;

	@Id
	private String username;

	private String email;

	@Unindexed
	private String hashedPassword, name, phone, cellPhone, city, district, address, dob, start;

	private int role;

	private Set<String> uuids;
	
	@Unindexed
	private boolean confirmed;

	@Unindexed
	private String salt;
	
	protected UserDAO(String username, String name, String email, String hashedPassword, String phone, String cellPhone, String city,
			String district, String address, String dob, int role, String start) {
		this.username = username;
		this.name = name;
		this.email = email;
		this.hashedPassword = hashedPassword;
		this.phone = phone;
		this.cellPhone = cellPhone;
		this.city = city;
		this.district = district;
		this.address = address;
		this.dob = dob;
		this.role = role;
		this.start = start;
		this.uuids = new HashSet<>();
		this.confirmed = false;
		byte[] saltBytes = new byte[10];
		try {
			SecureRandom.getInstanceStrong().nextBytes(saltBytes);
		} catch (NoSuchAlgorithmException e) {
		}
		this.salt = Base64.getEncoder().encodeToString(saltBytes);
	}
	
	public static UserDAO newInstance(UserDTO dto) {
		UserDAO dao = new UserDAO(dto.getUsername(), dto.getName(), dto.getEmail(), DigestUtils.sha512Hex(dto.getPassword()),
				dto.getPhone(), dto.getCellPhone(), dto.getCity(), dto.getDistrict(), dto.getAddress(),
				dto.getDateOfBirth(), 1, Utils.toString(LocalDateTime.now()));
		dao.validOrThrow();
		return dao;
	}

	@Override
	public void validOrThrow() {
		if (username == null || email == null || hashedPassword == null)
			throw new BadRequestException("");
	}

	public boolean addUUID(String uuid) {
		return uuids.add(uuid);
	}

	public boolean removeUUID(String uuid) {
		return uuids.remove(uuid);
	}

	public void merge(Map<String, String> update) {
		String param = update.get("name");
		if(param != null)
			setName(param);
		param = update.get("phone");
		if(param != null)
			setPhone(param);
		param = update.get("cellPhone");
		if(param != null)
			setCellPhone(param);
		param = update.get("city");
		if(param != null)
			setCity(param);
		param = update.get("district");
		if(param != null)
			setDistrict(param);
		param = update.get("address");
		if(param != null)
			setAddress(param);
		param = update.get("dob");
		if(param != null)
			setDob(param);
	}
}