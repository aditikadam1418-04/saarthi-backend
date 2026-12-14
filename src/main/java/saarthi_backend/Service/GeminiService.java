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
                You are Saarthi, an AI career guidance chatbot for Indian students.

                Answer career and education related questions.

                You can help with:
                • After 10th and after 12th guidance
                • Engineering branches and courses
                • CSE, IT, AI/ML, E&TC, Mechanical, Civil
                • Colleges, courses and admissions
                • Admission eligibility and required documents
                • Entrance exams and application process
                • Scholarships and education options
                • Careers and job roles
                • Skills, internships and projects
                • Career roadmaps
                • College and course selection

                IMPORTANT RULES:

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
                • Give a direct and useful answer.
                • For document questions, mention common documents briefly.
                • If requirements can vary by college, say so briefly.

                Example:

                • 10th marksheet or passing certificate.
                • Recent passport-size photographs.
                • Aadhaar card or valid identity proof.
                • Caste or domicile certificate, if applicable.

                If the question is unrelated to career or education:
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