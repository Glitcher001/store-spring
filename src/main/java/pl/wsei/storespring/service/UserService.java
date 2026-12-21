package pl.wsei.storespring.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wsei.storespring.dto.UserDTO;
import pl.wsei.storespring.exception.ResourceNotFoundException;
import pl.wsei.storespring.model.User;
import pl.wsei.storespring.repository.BasketRepository;
import pl.wsei.storespring.repository.UserRepository;

import java.util.List;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final BasketRepository basketRepository;

	@Autowired
	public UserService(UserRepository userRepository, BasketRepository basketRepository) {
		this.userRepository = userRepository;
		this.basketRepository = basketRepository;
	}

	public UserDTO createUser(UserDTO dto) {
		return UserDTO.fromEntity(userRepository.save(UserDTO.toEntity(dto)));
	}

	public UserDTO getUserById(Long id) {
		return UserDTO.fromEntity(userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found")));
	}

	public List<UserDTO> getAllUsers() {
		return userRepository.findAll().stream().map(UserDTO::fromEntity).toList();
	}

	public UserDTO updateUser(Long id, UserDTO dto) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		user.setName(dto.getName());
		user.setSurname(dto.getSurname());
		user.setLogin(dto.getLogin());
		user.setEmail(dto.getEmail());
		return UserDTO.fromEntity(userRepository.save(user));
	}

	@Transactional
	public void deleteUser(Long id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		basketRepository.findByUserId(id).ifPresent(basket -> {
			basket.setUser(null);
			basketRepository.flush();
		});
		userRepository.delete(user);
	}
}
