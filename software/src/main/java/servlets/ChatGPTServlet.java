package servlets;

import chatgpt_java_code.ChatGPT;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
public class ChatGPTServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Retrieve the question from the query parameter
        String userQuestion = request.getParameter("question");

        if (userQuestion == null || userQuestion.trim().isEmpty()) {
            response.setStatus(400); // Bad Request
            response.getWriter().write("{\"error\": \"Query parameter 'question' is required.\"}");
            return;
        }

        try {
            // Initialize ChatGPT with your API key
            ChatGPT chatGPT = new ChatGPT();
            chatGPT.key = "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"; // Replace with your actual API key

            // Get the response from ChatGPT
            String chatGPTResponse = chatGPT.getChatGPTResponse(userQuestion, "turbo");

            // Escape JSON special characters in the response
            String escapedResponse = chatGPTResponse.replace("\"", "\\\"");
            response.getWriter().write("{\"answer\": \"" + escapedResponse + "\"}");
        } catch (Exception e) {
            response.setStatus(500); // Internal Server Error
            response.getWriter().write("{\"error\": \"Failed to get a response from ChatGPT: " + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String userQuestion = request.getParameter("question");

        if (userQuestion == null || userQuestion.trim().isEmpty()) {
            response.setStatus(400); // Bad Request
            response.getWriter().write("{\"error\": \"Question is required.\"}");
            return;
        }

        try {
            ChatGPT chatGPT = new ChatGPT();
            chatGPT.key = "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"; // Replace with your actual API key
            String chatGPTResponse = chatGPT.getChatGPTResponse(userQuestion, "turbo");

            String escapedResponse = chatGPTResponse.replace("\"", "\\\"");
            response.getWriter().write("{\"answer\": \"" + escapedResponse + "\"}");
        } catch (Exception e) {
            response.setStatus(500); // Internal Server Error
            response.getWriter().write("{\"error\": \"Failed to get a response from ChatGPT: " + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }
}
