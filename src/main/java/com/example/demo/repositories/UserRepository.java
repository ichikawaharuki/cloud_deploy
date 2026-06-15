package com.example.demo.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.example.demo.entities.User;


public interface UserRepository extends CrudRepository<User, Integer> {

  public Optional<User> findByUsername(String username);

  public List<User> findByEnabled(Integer enabled);

  public List<User> findByUsernameContainingAndEnabled(String username, Integer enabled);
  
  public List<User> findByUsernameContaining(String username);

}
