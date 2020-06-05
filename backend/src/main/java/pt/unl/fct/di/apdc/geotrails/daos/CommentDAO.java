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
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = "comment")
public class CommentDAO implements DAO {

	private static final long serialVersionUID = -4751543191297017356L;

	@Id
	private Long id;

	@Unindexed
	private String text;

	private String owner, instant;

	private Long path;
	
	@Transient
	private String profilePic;

	protected CommentDAO(CommentDTO dto) {
		this.text = (dto.getText());
		this.instant = Long.toString(System.currentTimeMillis());
		this.owner = dto.getOwner();
		this.path = dto.getPath();
	}

	public static CommentDAO newInstance(CommentDTO comment) {
		CommentDAO com = new CommentDAO(comment);
		com.validOrThrow();
		return com;
	}

	@Override
	public void validOrThrow() {
		if(text == null || owner == null || path == null)
			throw new BadRequestException(BAD_REQUEST);
	}

}