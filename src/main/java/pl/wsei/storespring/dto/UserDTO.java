package pl.wsei.storespring.dto;

import pl.wsei.storespring.model.User;

public class UserDTO {

	private long id;
	private String name;
	private String surname;
	private String login;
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
