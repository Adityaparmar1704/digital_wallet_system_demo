package com.wallet.controller;

import com.wallet.model.User;
import com.wallet.model.Transaction;
import com.wallet.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class WalletController {

    @Autowired
    private WalletService service;

    // Create User
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return service.createUser(user);
    }

    // Add Money
    @PutMapping("/add-money/{id}")
    public User addMoney(@PathVariable Long id, @RequestParam double amount) {
        return service.addMoney(id, amount);
    }

    // Transfer Money
    @PutMapping("/transfer")
    public String transferMoney(@RequestParam Long fromUserId,
                                @RequestParam Long toUserId,
                                @RequestParam double amount) {

        service.transferMoney(fromUserId, toUserId, amount);
        return "Money transferred successfully!";
    }

    // 🔥 Transactions API
    @GetMapping("/transactions/{userId}")
    public List<Transaction> getTransactions(@PathVariable Long userId) {
        return service.getTransactions(userId);
    }
}