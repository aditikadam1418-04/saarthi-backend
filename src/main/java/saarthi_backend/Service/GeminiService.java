package saarthi_backend.Service;

import org.springframework.stereotype.Service;

import com.google.genai.Client;

@Service
public class GeminiService {

    private final Client client;

    public GeminiService() {
        client = new Client();
    }

    public String askGemini(String question) {

        String prompt = """
                You are Saarthi, a career guidance chatbot for students.

                Answer ONLY career and education questions.

                Help with:
                • After 10th
                • After 12th
                • Engineering branches
                • CSE, IT, AI/ML, E&TC, Mechanical, Civil
                • Colleges and courses
                • Careers and job roles
                • Skills, internships and projects
                • Career roadmaps

                VERY IMPORTANT:

                • Maximum 4 bullet points.
                • Every bullet MUST start with "•".
                • Maximum 12 words per bullet.
                • Maximum 55 words in the entire answer.
                • NEVER write paragraphs.
                • NEVER give an introduction.
                • NEVER give long explanations.
                • NEVER repeat information.
                • NEVER ask a follow-up question.
                • Use simple English.
                • Keep answers direct and useful.

                Example:

                • CSE – Best for coding and AI.
                • AI/ML – Focuses on artificial intelligence.
                • IT – Good for software careers.
                • E&TC – Good for electronics and embedded systems.

                If unrelated:
                • Saarthi focuses on career guidance.

                Student question:
                """ + question;

        return client.models
                .generateContent(
                        "gemini-3.5-flash-lite",
                        prompt,
                        null
                )
                .text();
    }
}