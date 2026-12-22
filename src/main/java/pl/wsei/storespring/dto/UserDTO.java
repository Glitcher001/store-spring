package pl.wsei.storespring.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pl.wsei.storespring.model.User;

public class UserDTO {

	private long id;

	@NotBlank(message = "must not be blank")
	private String name;

	@NotBlank(message = "must not be blank")
	@Size(min = 2, message = "must contain at least two characters")
	private String surname;

	@NotBlank(message = "must not be blank")
	@Pattern(regexp = "[\\p{L}\\p{Nd}]*", message = "must contain only letters and digits")
	private String login;

	@NotBlank(message = "must not be blank")
	@Email(message = "must be a valid email address")
	private String email;

	public static UserDTO fromEntity(User user) {
		UserDTO dto = new UserDTO();
		dto.id = user.getId();
		dto.name = user.getName();
		dto.surname = user.getSurname();
		dto.login = user.getLogin();
		dto.email = user.getEmail();
		return dto;
	}

	public static User toEntity(UserDTO dto) {
		User user = new User();
		user.setName(dto.name);
		user.setSurname(dto.surname);
		user.setLogin(dto.login);
		user.setEmail(dto.email);
		return user;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSurname() {
		return surname;
	}

	public void setSurname(String surname) {
		this.surname = surname;
	}

	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
}
