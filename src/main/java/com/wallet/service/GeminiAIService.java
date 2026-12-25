package com.wallet.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.wallet.model.Transaction;
import com.wallet.model.User;
import com.wallet.repository.TransactionRepository;
import com.wallet.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GeminiAIService {

    private final Client geminiClient;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public GeminiAIService(
            Client geminiClient,
            UserRepository userRepository,
            TransactionRepository transactionRepository) {

        this.geminiClient = geminiClient;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    public String askAI(Long userId, String question) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Transaction> transactions =
                transactionRepository.findByFromUserIdOrToUserId(userId, userId);

        String walletData = buildWalletData(user, transactions);

        String prompt = """
                You are an AI Financial Assistant for a Digital Wallet System.

                User Wallet Information:
                %s

                User Question:
                %s

                Answer the user's question using the wallet information above.
                Give a clear and simple answer.
                Do not invent financial data that is not provided.
                """.formatted(walletData, question);

        GenerateContentResponse response =
                geminiClient.models.generateContent(
                        "gemini-3.5-flash-lite",
                        prompt,
                        null
                );

        return response.text();
    }

    private String buildWalletData(User user, List<Transaction> transactions) {

        StringBuilder data = new StringBuilder();

        data.append("User Name: ").append(user.getName()).append("\n");
        data.append("Current Balance: ₹").append(user.getBalance()).append("\n");
        data.append("Transaction History:\n");

        for (Transaction transaction : transactions) {

            data.append("Amount: ₹")
                    .append(transaction.getAmount())
                    .append(", Type: ")
                    .append(transaction.getType())
                    .append(", From User: ")
                    .append(transaction.getFromUserId())
                    .append(", To User: ")
                    .append(transaction.getToUserId())
                    .append(", Time: ")
                    .append(transaction.getTimestamp())
                    .append("\n");
        }

        return data.toString();
    }
}