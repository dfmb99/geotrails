package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.BACK_OFFICE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.asResponse;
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
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CredentialsDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.services.UserService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@RestController
@RequestMapping(Constants.Rest.USERS)
public class UserController {

	@Autowired
	private UserService service;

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
		validate(request, response, END_USER);
		return asResponse(service.logout(request, response));
	}

	@GetMapping("/{username}")
	public ResponseEntity<UserDTO> getUser(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(new UserDTO(service.getUser(username)));
	}

	@PutMapping("/{username}")
	public ResponseEntity<UserDTO> updateUser(@PathVariable String username, @RequestBody UserDTO update,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(new UserDTO(service.update(username, update).get()));
	}

	@PutMapping("/password/{username}")
	public ResponseEntity<UserDTO> updatePassword(@PathVariable String username, @RequestParam String old,
			@RequestParam String pwd, HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(new UserDTO(service.updatePassword(username, old, pwd).get()));
	}

	@PutMapping("/email/{username}")
	public ResponseEntity<UserDTO> updateEmail(@PathVariable String username, @RequestParam String email,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(new UserDTO(service.updateEmail(username, email, request).get()));
	}

	@DeleteMapping("/{username}")
	public ResponseEntity<Void> delete(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteUser(username));
	}

	@PutMapping("/confirm/{username}")
	public ResponseEntity<Void> confirmEmail(@PathVariable String username) {
		return asResponse(service.confirmEmail(username));
	}

	@DeleteMapping("/pic/{username}")
	public ResponseEntity<Void> deletePic(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deletePic(username));
	}

	@PostMapping("/pic/{username}")
	public ResponseEntity<String> profilePic(@PathVariable String username, @RequestParam("file") MultipartFile file,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.profilePic(username, file));
	}

	@GetMapping("/all")
	public ResponseEntity<Page<UserDTO>> getUsers(@RequestParam Integer page, @RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "username") String order, HttpServletRequest request, HttpServletResponse response)
			throws InterruptedException, ExecutionException {
		validate(request, response, BACK_OFFICE);
		return asResponse(Utils.toDTO(service.findAll(page, size, order).get()));
	}

	@GetMapping("/all/{name}")
	public ResponseEntity<Page<UserDTO>> getUsersByName(@PathVariable String name, @RequestParam Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "username") String order, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, BACK_OFFICE);
		return asResponse(Utils.toDTO(service.findByName(name, page, size, order).get()));
	}
}