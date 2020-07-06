package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.evaluate;
import java.util.HashSet;
import java.util.Set;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@Getter
@Setter
@AllArgsConstructor
@Entity(name = Constants.Sterotype.USER)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserDAO implements DAO {

	private static final long serialVersionUID = -1588872382483177082L;

	@Id
	private String username;

	private String email, name, facebook, google;

	@Unindexed
	private String hashedPassword, phone, cellPhone, city, district, address, dob, start, photo, lang;
	
	private Integer role, score;

	private Set<String> uuids;
	
	private Set<Long> favPaths;
	
	@Unindexed
	private boolean[] preferences;
	
	@Unindexed
	private Boolean confirmed, blocked;
	
	protected UserDAO(UserDTO dto, String external) {
		this.username = (dto.getUsername());
		this.name = (dto.getName());
		this.email = dto.getEmail();
		this.hashedPassword = DigestUtils.sha512Hex(dto.getPassword());
		this.phone = dto.getPhone();
		this.cellPhone = dto.getCellPhone();
		this.city = (dto.getCity());
		this.district = (dto.getDistrict());
		this.address = (dto.getAddress());
		this.dob = dto.getDateOfBirth();
		this.role = 1;
		this.start = Long.toString(System.currentTimeMillis());
		this.uuids = new HashSet<>();
		this.photo = null;
		this.confirmed = false;
		this.blocked = false;
		this.favPaths = new HashSet<>();
	}
	
	public static UserDAO newInstance(UserDTO dto) {
		UserDAO dao = new UserDAO(dto, null);
		dao.validOrThrow();
		return dao;
	}

	public static UserDAO newInstance(String username, String name, String email, String photo, String from, String id, String lang) {
		UserDAO dao = new UserDAO();
		dao.setUsername(username);
		dao.setName(name);
		dao.setEmail(email);
		dao.setPhoto(photo);
		if(from.equals("google"))
			dao.setGoogle(id);
		else
			dao.setFacebook(id);
		dao.setBlocked(false);
		dao.setConfirmed(true);
		dao.setStart(Long.toString(System.currentTimeMillis()));
		dao.setUuids(new HashSet<>());
		dao.setRole(1);
		dao.setLang(lang);
		dao.validOrThrow();
		return dao;
	}
	
	@Override
	public void validOrThrow() {
		if (username == null || email == null || (google == null && facebook == null && hashedPassword == null))
			throw new BadRequest400Exception(BAD_REQUEST);
		evaluate(username);
		evaluate(name);
		evaluate(city);
		evaluate(district);
		evaluate(address);
	}

	public boolean addUUID(String uuid) {
		return uuids.add(uuid);
	}

	public boolean removeUUID(String uuid) {
		return uuids.remove(uuid);
	}

	public boolean addPath(Long path) {
		return favPaths.add(path);
	}
	
	public boolean rmvPath(Long path) {
		return favPaths.remove(path);
	}
	
	public void merge(UserDTO update) {
		String param = update.getName();
		if(param != null)
			setName(param);
		param = update.getPhone();
		if(param != null)
			setPhone(param);
		param = update.getCellPhone();
		if(param != null)
			setCellPhone(param);
		param = update.getCity();
		if(param != null)
			setCity(param);
		param = update.getDistrict();
		if(param != null)
			setDistrict(param);
		param = update.getAddress();
		if(param != null)
			setAddress(param);
		param = update.getDateOfBirth();
		if(param != null)
			setDob(param);
	}
}