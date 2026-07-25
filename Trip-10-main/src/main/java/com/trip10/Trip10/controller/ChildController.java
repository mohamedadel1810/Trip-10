package com.trip10.Trip10.controller;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.ChildRequest;
import com.trip10.Trip10.dto.ChildResponse;
import com.trip10.Trip10.service.ChildService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/customer/child")
public class ChildController {

    private final ChildService childService;

    @Autowired
    public ChildController(ChildService childService) {
        this.childService = childService;
    }

    private int currentCustomerId(Authentication authentication) {
        return Integer.parseInt(authentication.getName());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ChildResponse>>> getChildren(Authentication authentication) {
        return childService.findAllByCustomer(currentCustomerId(authentication)).toResponseEntity();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ChildResponse>> getChild(Authentication authentication, @PathVariable int id) {
        return childService.findById(id, currentCustomerId(authentication)).toResponseEntity();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ChildResponse>> addChild(Authentication authentication, @Valid @RequestBody ChildRequest request) {
        return childService.create(currentCustomerId(authentication), request).toResponseEntity();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ChildResponse>> updateChild(Authentication authentication, @PathVariable int id, @RequestBody ChildRequest request) {
        return childService.update(id, currentCustomerId(authentication), request).toResponseEntity();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteChild(Authentication authentication, @PathVariable int id) {
        return childService.delete(id, currentCustomerId(authentication)).toResponseEntity();
    }
}
