package com.wallet.service;

import com.wallet.model.User;
import com.wallet.model.Transaction;
import com.wallet.repository.UserRepository;
import com.wallet.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WalletService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // ✅ Create User
    public User createUser(User user) {
        return userRepository.save(user);
    }

    // ✅ Add Money + Transaction
    public User addMoney(Long userId, double amount) {

        User user = userRepository.findById(userId).orElseThrow();

        user.setBalance(user.getBalance() + amount);
        userRepository.save(user);

        // 💾 Save Transaction
        Transaction t = new Transaction();
        t.setToUserId(userId);
        t.setAmount(amount);
        t.setType("ADD");
        t.setTimestamp(LocalDateTime.now());

        transactionRepository.save(t);

        return user;
    }

    // ✅ Transfer Money + Transaction
    public void transferMoney(Long fromUserId, Long toUserId, double amount) {

        User fromUser = userRepository.findById(fromUserId).orElseThrow();
        User toUser = userRepository.findById(toUserId).orElseThrow();

        // ❗ Balance check
        if (fromUser.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        // 💸 Deduct + Add
        fromUser.setBalance(fromUser.getBalance() - amount);
        toUser.setBalance(toUser.getBalance() + amount);

        userRepository.save(fromUser);
        userRepository.save(toUser);

        // 💾 Save Transaction
        Transaction t = new Transaction();
        t.setFromUserId(fromUserId);
        t.setToUserId(toUserId);
        t.setAmount(amount);
        t.setType("TRANSFER");
        t.setTimestamp(LocalDateTime.now());

        transactionRepository.save(t);
    }

    // ✅ Get Single User
    public User getUser(Long id) {
        return userRepository.findById(id).orElseThrow();
    }

    // ✅ Get Transaction History
    public List<Transaction> getTransactions(Long userId) {
        return transactionRepository.findByFromUserIdOrToUserId(userId, userId);
    }
}