package com.vbs.demo.controller;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transaction;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins="*")
public class UserController {
    @Autowired
    UserRepo userRepo;

    @Autowired
    HistoryRepo historyRepo;

    @Autowired
    TransactionRepo transactionRepo;

    @PostMapping("/register")
    public String register(@RequestBody User user){
        userRepo.save(user);
        return "Signup Successful";

    }

    @PostMapping("/login")

    public String login(@RequestBody LoginDto u){
        User user=userRepo.findByusername(u.getUsername());
        if(user==null){
            return "User not found";
        }

        if(!u.getPassword().equals(user.getPassword())){
            return "password incorrect";
        }

        if(!u.getRole().equals(user.getRole())){
            return "Role incorrect";
        }

        return String.valueOf(user.getId());

    }

    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id){
        User user=userRepo.findById(id).orElseThrow(()->new RuntimeException("user not found"));
        DisplayDto displaydto=new DisplayDto();
        displaydto.setUsername(user.getUsername());
        displaydto.setBalance(user.getBalance());

        return displaydto;



    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj){
        User user=userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("Not Found"));

        if(obj.getKey().equalsIgnoreCase("name")){
            if(obj.getValue().equals(user.getName())) return "cannot be same";
            user.setName(obj.getValue());

        }
        else  if(obj.getKey().equalsIgnoreCase("password")){
            if(obj.getValue().equals(user.getPassword())) return "cannot be same";
            user.setPassword(obj.getValue());

        }

        else  if(obj.getKey().equalsIgnoreCase("email")){
            if(obj.getValue().equals(user.getPassword())) return "cannot be same";
            User user2=userRepo.findByEmail(obj.getValue());
            if(user2!=null) return "Email already Exists";
                user.setEmail(obj.getValue());

        }

        else{
            return "Invalid key";
        }

        userRepo.save(user);
        return "Updated Successfully";
    }

    @PostMapping("/add/{adminId}")
    public String add(@RequestBody User user,@PathVariable int adminId ){
        History h1=new History();
        h1.setDescription("Admin"+adminId+" created user "+user.getUsername());
        userRepo.save(user);

        if(user.getBalance()>0){
            User user2=userRepo.findByusername(user.getUsername());
            Transaction t=new Transaction();
            t.setAmount(user.getBalance());
            t.setCurrBalance(user.getBalance());
            t.setDescription("Rs "+user.getBalance()+" Deposit Successfull");
            t.setUserId(user2.getId());
            transactionRepo.save(t);

        }
        historyRepo.save(h1);
        return  "Added successfully";
    }

    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String delete(@PathVariable int userId,@PathVariable int adminId){
        User user=userRepo.findById(userId).orElseThrow(()->new RuntimeException("Not Found"));

        if(user.getBalance()>0){
            return "Balance must be zero";
        }

        History h1=new History();

        h1.setDescription("Admin "+adminId+" Deleted User "+user.getUsername());

        historyRepo.save(h1);
        userRepo.delete(user);

        return "User Deleted Successfully";

    }

    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy,@RequestParam String order){
        Sort sort;

        if(order.equalsIgnoreCase("desc")){
            sort=Sort.by(sortBy).descending();

        }
        else{
            sort=Sort.by(sortBy).ascending();
        }

        return userRepo.findAllByRole("customer",sort);


    }


    @GetMapping("/users/{keyword}")
    public List<User> getUser(@PathVariable String keyword ){
        return userRepo.findByUsernameContainingIgnoreCaseAndRole(keyword,"customer") ;
    }



















}
