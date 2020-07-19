package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.CommentDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.COMMENT)
public class CommentDAO implements DAO {

	private static final long serialVersionUID = -4751543191297017356L;

	@Id
	private Long id;

	@Unindexed
	private String text;

	private String owner, instant, title;

	private Long path, group;
	
	@Transient
	private String profilePic;

	protected CommentDAO(CommentDTO dto) {
		this.text = dto.getText();
		this.instant = Long.toString(System.currentTimeMillis());
		this.owner = dto.getOwner();
		this.path = dto.getPath();
		this.group = dto.getGroup();
		this.title = dto.getTitle();
		this.profilePic = dto.getProfilePic();
	}

	public static CommentDAO newInstance(CommentDTO comment) {
		CommentDAO com = new CommentDAO(comment);
		com.validOrThrow();
		return com;
	}

	@Override
	public void validOrThrow() {
		if(text == null || owner == null || (path == null && group == null))
			throw new BadRequest400Exception(BAD_REQUEST);
	}
}