package com.crio.qcontest.services;

 import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.crio.qcontest.entities.User;
import com.crio.qcontest.repositories.IUserRepository;

public class UserService{

    private final IUserRepository userRepository;

    public UserService(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Creates a new user with the specified name.
     * @param name Name of the user.
     * @return Created User object.
     */
    public User createUser(String name) {
        //return null;
        User newUser= new User(name);
        User user=userRepository.save(newUser);
        return user;
    }

    /**
     * Retrieves a list of users sorted by their score.
     * @param order Sorting order ("ASC" for ascending, "DESC" for descending).
     * @return List of users sorted by score as per the specified order.
     */
    public List<User> showLeaderBoard(String order) {
        //collecting all the users from the user repository class by using findAll() method.
        List<User> users=userRepository.findAll();
        //comparison sorting logic
        users.sort((u1,u2) -> 
        "asc".equalsIgnoreCase(order)?Integer.compare(u1.getScore(), u2.getScore())  //ascending order in lambda exp
        :Integer.compare(u2.getScore(),u1.getScore()));                              //descending order in lambda exp

        return users;
    } 
}