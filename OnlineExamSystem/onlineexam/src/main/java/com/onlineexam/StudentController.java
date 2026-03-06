package com.onlineexam;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Map;

@Controller
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private QuestionRepository questionRepository;

    /* =========================
            HOME PAGE
    ========================== */

    @GetMapping("/")
    public String home() {
        return "index";
    }

    /* =========================
            ADMIN LOGIN
    ========================== */

    @GetMapping("/admin-login")
    public String adminLoginPage() {
        return "admin_login";
    }

    @PostMapping("/admin-login")
    public String adminLogin(@RequestParam String email,
                             @RequestParam String password,
                             Model model) {

        if(email.equals("supekaryash06@gmail.com") && password.equals("1234")) {
            return "redirect:/admin-dashboard";
        }

        model.addAttribute("error", "Invalid Admin Credentials");
        return "admin_login";
    }

    /* =========================
            ADMIN SECTION
    ========================== */

    @GetMapping("/admin-dashboard")
    public String adminDashboard() {
        return "admin_dashboard";
    }

    @GetMapping("/create-exam")
    public String createExamPage() {
        return "create_exam";
    }

    @PostMapping("/save-exam")
    public String saveExam(Exam exam) {
        examRepository.save(exam);
        return "redirect:/admin-dashboard";
    }

    @GetMapping("/add-question")
    public String addQuestionPage(Model model) {
        model.addAttribute("question", new Question());
        model.addAttribute("exams", examRepository.findAll());
        return "add_question";
    }

    @PostMapping("/save-question")
    public String saveQuestion(Question question) {
        questionRepository.save(question);
        return "redirect:/admin-dashboard";
    }

    @PostMapping("/save-and-new")
    public String saveAndNew(Question question) {
        questionRepository.save(question);
        return "redirect:/add-question";
    }

    @GetMapping("/view-question-paper")
    public String viewQuestionPaper(Model model) {
        List<Question> questions = questionRepository.findAll();
        model.addAttribute("questions", questions);
        return "question_paper";
    }

    @PostMapping("/delete-question/{id}")
    public String deleteQuestion(@PathVariable Long id) {
        questionRepository.deleteById(id);
        return "redirect:/view-question-paper";
    }

    /* =========================
            VIEW STUDENTS
    ========================== */

    @GetMapping("/view-students")
    public String viewStudents(Model model) {
        List<Student> students = studentRepository.findAll();
        model.addAttribute("students", students);
        return "view_students";
    }

    /* =========================
            STUDENT SECTION
    ========================== */

    @GetMapping("/student-dashboard")
    public String studentDashboard() {
        return "student_dashboard";
    }

    @GetMapping("/attempt-exam-list")
    public String attemptExamList(Model model) {
        List<Exam> exams = examRepository.findAll();
        model.addAttribute("exams", exams);
        return "attempt_exam_list";
    }

    @GetMapping("/attempt-exam/{id}")
    public String attemptExam(@PathVariable Long id, Model model) {

        Optional<Exam> examOptional = examRepository.findById(id);

        if (examOptional.isEmpty()) {
            return "redirect:/attempt-exam-list";
        }

        Exam exam = examOptional.get();

        // IMPORTANT FIX
        List<Question> questions = questionRepository.findByExam(exam);

        model.addAttribute("exam", exam);
        model.addAttribute("questions", questions);

        return "attempt_exam";
    }

    /* =========================
        LOGOUT
========================= */

@GetMapping("/logout")
public String logout() {
    return "redirect:/";
}


/* =========================
        STUDENT LOGIN
========================= */

@GetMapping("/student-login")
public String studentLoginPage() {
    return "student_login";
}

@PostMapping("/student-login")
public String studentLogin(@RequestParam String email,
                           @RequestParam String password,
                           Model model) {

    Optional<Student> studentOptional = studentRepository.findByEmail(email);

    if (studentOptional.isPresent()) {

        Student student = studentOptional.get();

        if (student.getPassword().equals(password)) {
            return "redirect:/student-dashboard";
        }
    }

    model.addAttribute("error", "Invalid Email or Password");
    return "student_login";
}

@PostMapping("/submit-exam/{id}")
public String submitExam(@PathVariable Long id,
                         @RequestParam Map<String, String> allParams,
                         Model model) {

    Optional<Exam> examOptional = examRepository.findById(id);

    if (examOptional.isEmpty()) {
        return "redirect:/attempt-exam-list";
    }

    Exam exam = examOptional.get();

    List<Question> questions = questionRepository.findByExam(exam);

    int score = 0;

    for (Question q : questions) {

        String selectedAnswer = allParams.get("q_" + q.getId());

        if (selectedAnswer != null &&
            selectedAnswer.equalsIgnoreCase(q.getCorrectAnswer())) {
            score++;
        }
    }

    model.addAttribute("score", score);
    model.addAttribute("total", questions.size());

    return "result";
}

/* =========================
        VIEW RESULT
========================= */

@GetMapping("/view-result")
public String viewResult(Model model) {

    
    return "result";
}

}