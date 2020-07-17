package pt.unl.fct.di.apdc.geotrails.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;

@Getter
@NoArgsConstructor
public class CommentDTO {

	private Long id, path, group;
	private String text, owner, instant, profilePic, title;
	
	protected CommentDTO(CommentDAO comment) {
		this.id = comment.getId();
		this.path = comment.getPath();
		this.text = comment.getText();
		this.owner = comment.getOwner();
		this.instant = comment.getInstant().toString();
		this.profilePic = comment.getProfilePic();
		this.title = comment.getTitle();
		this.group = comment.getGroup();
	}
	
	public static CommentDTO newInstance(CommentDAO comment) {
		return new CommentDTO(comment);
	}
}