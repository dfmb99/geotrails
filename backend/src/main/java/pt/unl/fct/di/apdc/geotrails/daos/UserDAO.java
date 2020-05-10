package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;

import lombok.AllArgsConstructor;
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
@AllArgsConstructor
@Entity(name = Constants.Sterotype.USER)
public class UserDAO implements DAO {

	private static final long serialVersionUID = -1588872382483177082L;

	@Id
	private String username;

	private String email;

	@Unindexed
	private String hashedPassword, name, phone, cellPhone, city, district, address, dob, start;
	
	@Transient
	private String photo;

	private int role;

	private Set<String> uuids;
	
	@Unindexed
	private Boolean confirmed, blocked;
	
	protected UserDAO(UserDTO dto) {
		this.username = dto.getUsername();
		this.name = dto.getName();
		this.email = dto.getEmail();
		this.hashedPassword = DigestUtils.sha512Hex(dto.getPassword());
		this.phone = dto.getPhone();
		this.cellPhone = dto.getCellPhone();
		this.city = dto.getCity();
		this.district = dto.getDistrict();
		this.address = dto.getAddress();
		this.dob = dto.getDateOfBirth();
		this.role = 1;
		this.start = Long.toString(System.currentTimeMillis());
		this.uuids = new HashSet<>();
		this.photo = null;
		this.confirmed = false;
		this.blocked = false;
	}
	
	public static UserDAO newInstance(UserDTO dto) {
		UserDAO dao = new UserDAO(dto);
		dao.validOrThrow();
		return dao;
	}

	@Override
	public void validOrThrow() {
		if (username == null || email == null || hashedPassword == null)
			throw new BadRequestException(BAD_REQUEST);
	}

	public boolean addUUID(String uuid) {
		return uuids.add(uuid);
	}

	public boolean removeUUID(String uuid) {
		return uuids.remove(uuid);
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