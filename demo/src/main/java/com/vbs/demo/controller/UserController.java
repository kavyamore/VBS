package com.vbs.demo.controller;
import com.vbs.demo.dto.Displaydto;
import com.vbs.demo.dto.Displaydto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static java.util.Collections.sort;

@RestController
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    UserRepo userrepo;
    @Autowired
    HistoryRepo historyRepo;
    @PostMapping("/register")
    public String register(@RequestBody User user)
    {
        userrepo.save(user);
        History h1= new History();
        h1.setDescription("User self created :"+ user.getUsername());
        historyRepo.save(h1);
        return "Signup Successful";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u)
    {
        User user = userrepo.findByUsername(u.getUsername());
        if(user==null)
        {
            return "User not found";
        }
        if(!u.getPassword().equals(user.getPassword()))
        {
            return "Password incorrect";
        }
        if(!u.getRole().equals(user.getRole()))
        {
            return "Role incorrect";
        }
        return String.valueOf(user.getId());
    }

    @GetMapping("/get-details/{id}")
    public Displaydto display (@PathVariable int id)
    {
        User user = userrepo.findById(id).orElseThrow(()->new RuntimeException("user not found"));
        Displaydto displayDto = new Displaydto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User user = userrepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("Not found"));
        History h1= new History();
        if(obj.getKey().equalsIgnoreCase("name"))
        {
            if(user.getName().equalsIgnoreCase(obj.getValue())) return "cannot be same";
            h1.setDescription("User changed Name from"+user.getName()+"to"+obj.getValue());
            user.setName(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("password"))
        {
            if(user.getPassword().equalsIgnoreCase(obj.getValue())) return " Cannot be same";
            h1.setDescription("User changed password : "+user.getUsername());
            user.setPassword(obj.getValue());
        } else if (obj.getKey().equalsIgnoreCase("email"))
        {
            if(user.getEmail().equalsIgnoreCase(obj.getValue())) return "Cannot be same";
            User user2 = userrepo.findByEmail(obj.getValue());
            if(user2!= null) return "Email already exists";
            h1.setDescription("User changed Email from"+user.getEmail()+"to"+obj.getValue());
            user.setEmail(obj.getValue());


        }
        else{
            return "Invalid Key";
        }
        historyRepo.save(h1);
        userrepo.save(user);
        userrepo.save(user);
        return "Update done Successfully";
    }

    @PostMapping("/add/{adminId}")
    public String add(@RequestBody User user,@PathVariable int adminId)
    {
        History h1= new History();
        h1.setDescription("User" +user.getUsername()+" Created by admin:"+adminId);
        historyRepo.save(h1);
        userrepo.save(user);
        return "Successfully added";
    }

    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy, @RequestParam String order)
    {
        Sort sort;
        if(order.equalsIgnoreCase("desc"))
        {
            sort = Sort.by(sortBy).descending();
        }
        else {
            sort= Sort.by(sortBy).ascending();
        }
        return userrepo.findAllByRole("customer", sort);

    }
    @GetMapping("/users/{keyword}")
    public List<User> getUser(@PathVariable String keyword)
    {
        return userrepo.findByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }

    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId, @PathVariable int adminId)
    {
        User user = userrepo.findById(userId)
                .orElseThrow(()->new RuntimeException("Not found"));
        if(user.getBalance()>0)
        {
            return "Balance should be zero";
        }
        History h1= new History();
        h1.setDescription("User" +user.getUsername()+" Created by admin:"+adminId);
        historyRepo.save(h1);
        userrepo.delete(user);
        return "User Deleted Successfully";
    }




}
