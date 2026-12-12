package com.acciojobs.securityLabs;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    List<String> students = new ArrayList<>(List.of("John", "Jane"));

    @GetMapping
    public List<String> getStudents(){
        return students;
    }

    @GetMapping("/csrf")
    public CsrfToken getToken(HttpServletRequest request){
        return (CsrfToken) request.getAttribute("_csrf");
    }

    @PostMapping
    List<String> updateStudents(@RequestBody String name){
        students.add(name);
        return students;
    }
}
