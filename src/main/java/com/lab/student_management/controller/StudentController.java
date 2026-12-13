package com.lab.student_management.controller;

import com.lab.student_management.dto.StudentRequest;
import com.lab.student_management.dto.StudentResponse;
import com.lab.student_management.entity.Student;
import com.lab.student_management.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @PostMapping
    public StudentResponse createStudent(
            @Valid @RequestBody StudentRequest request) {

        Student student = new Student();
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setAge(request.getAge());

        Student savedStudent = studentRepository.save(student);

        return new StudentResponse(
                savedStudent.getId(),
                savedStudent.getName(),
                savedStudent.getEmail(),
                savedStudent.getAge()
        );
    }

    @GetMapping
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(student -> new StudentResponse(
                        student.getId(),
                        student.getName(),
                        student.getEmail(),
                        student.getAge()
                ))
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(
            @PathVariable Long id) {

        return studentRepository.findById(id)
                .map(student -> ResponseEntity.ok(
                        new StudentResponse(
                                student.getId(),
                                student.getName(),
                                student.getEmail(),
                                student.getAge()
                        )
                ))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequest request) {

        return studentRepository.findById(id)
                .map(student -> {
                    student.setName(request.getName());
                    student.setEmail(request.getEmail());
                    student.setAge(request.getAge());

                    Student updatedStudent =
                            studentRepository.save(student);

                    return ResponseEntity.ok(
                            new StudentResponse(
                                    updatedStudent.getId(),
                                    updatedStudent.getName(),
                                    updatedStudent.getEmail(),
                                    updatedStudent.getAge()
                            )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {

        if (!studentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        studentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}