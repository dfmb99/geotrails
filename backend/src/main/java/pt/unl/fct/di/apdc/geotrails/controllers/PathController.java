package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.decode;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;

import java.util.concurrent.ExecutionException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.daos.RatingDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CommentDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.PathDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.RatingDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.services.PathService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@RestController
@RequestMapping(Constants.Rest.PATH)
public class PathController extends AbstractController {

	@Autowired
	private PathService service;

	@PostMapping
	public ResponseEntity<PathDTO> addPath(@RequestBody PathDTO path, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(PathDTO.newInstance(service.addPath(PathDAO.newInstance(path)).get()));
	}

	@PutMapping("/pic/{id}")
	public ResponseEntity<Void> setPathPics(@PathVariable Long id, @RequestParam("files") MultipartFile[] files,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.setPathPics(id, files));
	}
	
	@PutMapping("/picraw/{id}")
	public ResponseEntity<Void> setPathPics(@PathVariable Long id, @RequestBody byte[] file,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.setPathPicsRaw(id, file));
	}

	@GetMapping("/{id}")
	public ResponseEntity<PathDTO> getPath(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		Object[] obj = validate(request, response, END_USER);
		return asResponse(PathDTO.newInstance(service.getPath(id, (String) obj[0])));
	}

	@PutMapping
	public ResponseEntity<PathDAO> editPath(@RequestBody PathDTO path, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.editPath(path));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePath(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deletePath(id));
	}

	@PostMapping("/comment")
	public ResponseEntity<CommentDTO> addComment(@RequestBody CommentDTO comment, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(CommentDTO.newInstance(service.addComment(CommentDAO.newInstance(comment)).get()));
	}

	@GetMapping("/comment/{id}")
	public ResponseEntity<CommentDTO> getComment(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(CommentDTO.newInstance(service.getComment(id)));
	}

	@DeleteMapping("/comment/{id}")
	public ResponseEntity<Void> deleteComment(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteComment(id));
	}

	@PostMapping("/rating")
	public ResponseEntity<Void> addRating(@RequestBody RatingDTO rating, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.addRating(RatingDAO.newInstance(rating)));
	}

	@DeleteMapping("/rating/{id}")
	public ResponseEntity<Void> deleteRating(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteRating(id));
	}

	@GetMapping("/followers/{path}")
	public ResponseEntity<Page<UserDTO>> followers(Long path, Integer page, Integer size,
			HttpServletRequest request, HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toUserDTO(service.followers(path, page, size).get()));
	}

	@GetMapping("/all")
	public ResponseEntity<Page<PathDTO>> findPaths(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		Object[] args = validate(request, response, END_USER);
		return asResponse(Utils.toPathDTO(service.findPaths(by, decode(value), page, size, order, orderDir, (String) args[0]).get()));
	}

	@GetMapping("/comment/all")
	public ResponseEntity<Page<CommentDTO>> findComments(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(
				Utils.toCommentDTO(service.findComments(by, decode(value), page, size, order, orderDir).get()));
	}

	@GetMapping("/ratings/all")
	public ResponseEntity<Page<RatingDTO>> findRatings(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toRatingDTO(service.findRatings(by, decode(value), page, size, order, orderDir).get()));
	}
}