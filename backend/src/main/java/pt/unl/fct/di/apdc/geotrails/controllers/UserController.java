package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Utils.asResponse;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.*;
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
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CredentialsDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.services.UserService;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageType;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Notifications;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@RestController
@RequestMapping(Constants.Rest.USERS)
@Slf4j
public class UserController {

	@Autowired
	private UserService service;
	
	@Autowired
	private Notifications notifs;

	@PostMapping
	public ResponseEntity<Void> register(@RequestBody UserDTO user, HttpServletRequest request,
			HttpServletResponse response) {
		return asResponse(service.register(UserDAO.newInstance(user), request, response));
	}

	@PutMapping
	public ResponseEntity<Void> login(@RequestBody CredentialsDTO credentials, HttpServletRequest request,
			HttpServletResponse response) {
		return asResponse(service.login(credentials, request, response));
	}

	@DeleteMapping
	public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
		return asResponse(service.logout(request, response));
	}
	
	@PutMapping("/confirm/{username}")
	public ResponseEntity<Void> confirmEmail(@PathVariable String username) {
		return asResponse(service.confirmEmail(username));
	}

	@DeleteMapping("/{username}")
	public ResponseEntity<Void> delete(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteUser(username));
	}

	@GetMapping("/{username}")
	public ResponseEntity<UserDTO> getUser(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(new UserDTO(service.getUser(username).get()));
	}

	@GetMapping
	public ResponseEntity<Page<UserDTO>> getUsers(Integer page, Integer size, String order, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, BACK_OFFICE);
		return asResponse(Utils.toDTO(service.findAll(page, size, order).get()));
	}

	@PostMapping("/pic/{username}")
	public ResponseEntity<String> profilePic(@PathVariable String username, @RequestParam("file") MultipartFile file,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.profilePic(username, file));
	}

	@DeleteMapping("/pic/{username}")
	public ResponseEntity<Void> deletePic(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deletePic(username));
	}
	
	@GetMapping("/test")
	public void test() {
		notifs.confirmationEmail("Gonçalo Condeço", "goncalo.acondeco@gmail.com", "pt");
	}
	
	@PostMapping("/put/{filename}")
	public void upload(@PathVariable String filename, @RequestParam MultipartFile file) {
		log.info("OLA");
		CloudStorage.uploadPrivate(filename, CloudStorageFolder.SYSTEM, CloudStorageType.HTML, file);
	}
}